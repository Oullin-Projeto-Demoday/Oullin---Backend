package br.com.oullin.oullin_delivery.DTO.response;

import java.time.LocalDateTime;

public record ComentarioResponseDTO(
        Long idComentario,
        Integer nota,
        String comentario,
        LocalDateTime dataEnvio,
        Long idUsuario,
        String nomeUsuario,
        Long idPedido,
        Long idRestaurante
) {
}
