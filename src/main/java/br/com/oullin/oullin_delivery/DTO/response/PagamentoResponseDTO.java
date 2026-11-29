package br.com.oullin.oullin_delivery.DTO.response;

import java.math.BigDecimal;

public record PagamentoResponseDTO(
        Long idPagamento,
        String metodo,
        String status,
        BigDecimal valorPago,
        String codigoAutorizacao,
        String transacaoGatewayId,
        String mensagemRetorno,
        Long idPedido
) {
}
