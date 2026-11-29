package br.com.oullin.oullin_delivery.DTO.response;

import java.math.BigDecimal;

public record RestauranteResumoDTO(
        Long idRestaurante,
        String nomeFantasia,
        String marca,
        String status,
        boolean ativo,
        String fotoUrl,
        BigDecimal avaliacaoMedia,
        Integer totalAvaliacoes,
        BigDecimal taxaEntrega,
        Integer tempoEntregaMinuto,
        BigDecimal pedidoMinimo,
        String bairro,
        String cidade
) {
}
