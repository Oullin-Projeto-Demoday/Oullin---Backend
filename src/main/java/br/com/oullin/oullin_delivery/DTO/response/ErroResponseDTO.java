package br.com.oullin.oullin_delivery.DTO.response;

import java.time.LocalDateTime;
import java.util.Map;

public record ErroResponseDTO(
        LocalDateTime timestamp,
        int status,
        String erro,
        String mensagem,
        Map<String, String> campos
) {

    public static ErroResponseDTO de(int status, String erro, String mensagem) {
        return new ErroResponseDTO(LocalDateTime.now(), status, erro, mensagem, null);
    }

    public static ErroResponseDTO de(int status, String erro, String mensagem, Map<String, String> campos) {
        return new ErroResponseDTO(LocalDateTime.now(), status, erro, mensagem, campos);
    }
}
