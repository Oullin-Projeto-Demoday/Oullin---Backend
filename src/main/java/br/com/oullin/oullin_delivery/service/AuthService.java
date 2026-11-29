package br.com.oullin.oullin_delivery.service;

import br.com.oullin.oullin_delivery.DTO.UsuarioDTO;
import br.com.oullin.oullin_delivery.DTO.request.LoginDTO;
import br.com.oullin.oullin_delivery.DTO.response.TokenResponseDTO;
import br.com.oullin.oullin_delivery.exception.AcessoNegadoException;
import br.com.oullin.oullin_delivery.exception.NaoAutenticadoException;
import br.com.oullin.oullin_delivery.exception.RegraNegocioException;
import br.com.oullin.oullin_delivery.mapper.ResponseMapper;
import br.com.oullin.oullin_delivery.model.Usuario;
import br.com.oullin.oullin_delivery.repository.UsuarioRepository;
import br.com.oullin.oullin_delivery.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioService usuarioService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository,
                       UsuarioService usuarioService,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.usuarioService = usuarioService;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public TokenResponseDTO registrar(UsuarioDTO dto) {
        Usuario usuario = usuarioService.cadastrarUsuario(dto);
        return gerarToken(usuario);
    }

    @Transactional(readOnly = true)
    public TokenResponseDTO login(LoginDTO dto) {
        String email = dto.email().trim().toLowerCase(Locale.ROOT);

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new NaoAutenticadoException("Email ou senha inválidos"));

        if (!usuario.isAtivo()) {
            throw new AcessoNegadoException("Usuário inativo");
        }

        if (usuario.getProvedorLogin() != null && usuario.getProvedorLogin() != Usuario.ProvedorLogin.Local) {
            throw new RegraNegocioException("Este usuário utiliza login social");
        }

        if (!passwordEncoder.matches(dto.senha(), usuario.getSenha())) {
            throw new NaoAutenticadoException("Email ou senha inválidos");
        }

        return gerarToken(usuario);
    }

    private TokenResponseDTO gerarToken(Usuario usuario) {
        String token = jwtService.gerar(usuario);
        return new TokenResponseDTO(
                token,
                "Bearer",
                jwtService.getExpiracaoMs(),
                ResponseMapper.usuario(usuario)
        );
    }
}
