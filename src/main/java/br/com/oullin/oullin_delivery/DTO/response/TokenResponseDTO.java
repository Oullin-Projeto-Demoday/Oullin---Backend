package br.com.oullin.oullin_delivery.DTO.response;

public record TokenResponseDTO(
        String token,
        String tipo,
        long expiraEmMs,
        UsuarioResponseDTO usuario
) {
}
