package br.com.oullin.oullin_delivery.DTO.response;

import java.math.BigDecimal;
import java.util.List;

public record PratoResponseDTO(
        Long idPrato,
        String nome,
        BigDecimal preco,
        String tipo,
        Integer tempoMedioPreparoMinuto,
        String fotoUrl,
        Long idRestaurante,
        String nomeRestaurante,
        List<String> ingredientes,
        List<String> utensilios,
        List<String> restricoes
) {
}
