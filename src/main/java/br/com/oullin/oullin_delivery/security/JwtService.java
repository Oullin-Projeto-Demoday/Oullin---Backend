package br.com.oullin.oullin_delivery.security;

import br.com.oullin.oullin_delivery.model.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class JwtService {

    private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DECODER = Base64.getUrlDecoder();
    private static final String HEADER = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";

    private final byte[] segredo;
    private final long expiracaoMs;
    private final ObjectMapper objectMapper;

    public JwtService(@Value("${app.jwt.secret}") String segredo,
                      @Value("${app.jwt.expiration-ms:86400000}") long expiracaoMs,
                      ObjectMapper objectMapper) {
        if (segredo == null || segredo.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("app.jwt.secret deve ter pelo menos 32 bytes");
        }
        this.segredo = segredo.getBytes(StandardCharsets.UTF_8);
        this.expiracaoMs = expiracaoMs;
        this.objectMapper = objectMapper;
    }

    public long getExpiracaoMs() {
        return expiracaoMs;
    }

    public String gerar(Usuario usuario) {
        try {
            long agora = System.currentTimeMillis() / 1000;
            Map<String, Object> claims = new LinkedHashMap<>();
            claims.put("sub", String.valueOf(usuario.getIdUsuario()));
            claims.put("email", usuario.getEmail());
            claims.put("iat", agora);
            claims.put("exp", agora + (expiracaoMs / 1000));

            String header = ENCODER.encodeToString(HEADER.getBytes(StandardCharsets.UTF_8));
            String payload = ENCODER.encodeToString(objectMapper.writeValueAsBytes(claims));
            String assinatura = ENCODER.encodeToString(assinar(header + "." + payload));

            return header + "." + payload + "." + assinatura;
        } catch (Exception e) {
            throw new IllegalStateException("Não foi possível gerar o token", e);
        }
    }

    public Optional<TokenPayload> validar(String token) {
        try {
            String[] partes = token.split("\\.");
            if (partes.length != 3) {
                return Optional.empty();
            }

            String esperada = ENCODER.encodeToString(assinar(partes[0] + "." + partes[1]));
            if (!MessageDigest.isEqual(esperada.getBytes(StandardCharsets.UTF_8),
                    partes[2].getBytes(StandardCharsets.UTF_8))) {
                return Optional.empty();
            }

            Map<String, Object> claims = objectMapper.readValue(
                    DECODER.decode(partes[1]), new TypeReference<Map<String, Object>>() {
                    });

            long exp = ((Number) claims.get("exp")).longValue();
            if (exp < System.currentTimeMillis() / 1000) {
                return Optional.empty();
            }

            Long idUsuario = Long.valueOf(String.valueOf(claims.get("sub")));
            String email = claims.get("email") == null ? null : String.valueOf(claims.get("email"));

            return Optional.of(new TokenPayload(idUsuario, email));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    private byte[] assinar(String conteudo) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(segredo, "HmacSHA256"));
            return mac.doFinal(conteudo.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Falha ao assinar o token", e);
        }
    }

    public record TokenPayload(Long idUsuario, String email) {
    }
}
