package br.com.oullin.oullin_delivery.DTO.response;

import java.math.BigDecimal;

public record ItemPedidoResponseDTO(
        Long idPrato,
        String nome,
        Integer quantidade,
        BigDecimal precoUnitario,
        BigDecimal total
) {
}
