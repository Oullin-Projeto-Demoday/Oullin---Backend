package br.com.oullin.oullin_delivery.DTO.response;

import java.time.LocalDateTime;

public record NotificacaoResponseDTO(
        Long idNotificacao,
        String mensagem,
        String status,
        Boolean lido,
        LocalDateTime horarioEnvio,
        Long idPedido,
        Long idRestaurante
) {
}
