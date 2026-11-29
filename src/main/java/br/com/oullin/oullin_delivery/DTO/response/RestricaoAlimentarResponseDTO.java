package br.com.oullin.oullin_delivery.DTO.response;

public record RestricaoAlimentarResponseDTO(
        Long idRestricao,
        String nome,
        String nivelSensibilidade,
        Boolean contaminacaoCruzada,
        String descricao
) {
}
