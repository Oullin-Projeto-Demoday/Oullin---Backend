package br.com.oullin.oullin_delivery.DTO.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RestauranteResponseDTO(
        Long idRestaurante,
        String cnpj,
        String nomeFantasia,
        String razaoSocial,
        String marca,
        String status,
        boolean ativo,
        Boolean aceiteTermos,
        String versaoTermos,
        BigDecimal taxaComissaoPlataforma,
        BigDecimal taxaEntrega,
        Integer tempoEntregaMinuto,
        BigDecimal pedidoMinimo,
        BigDecimal avaliacaoMedia,
        Integer totalAvaliacoes,
        String fotoUrl,
        LocalDateTime dataCadastro,
        EnderecoResponseDTO endereco
) {
}
