package br.com.oullin.oullin_delivery.DTO.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponseDTO(
        Long idPedido,
        String status,
        BigDecimal subTotal,
        BigDecimal valorEntrega,
        BigDecimal valorDesconto,
        BigDecimal valorTotal,
        LocalDateTime criadoEm,
        LocalDateTime pagamentoEm,
        LocalDateTime previsaoEntrega,
        LocalDateTime despachoEm,
        LocalDateTime entregaEm,
        String observacao,
        Long idUsuario,
        String nomeUsuario,
        Long idRestaurante,
        String nomeRestaurante,
        EnderecoResponseDTO enderecoEntrega,
        Long idEntregador,
        String nomeEntregador,
        List<ItemPedidoResponseDTO> itens,
        PagamentoResponseDTO pagamento
) {
}
