package br.com.oullin.oullin_delivery.DTO.response;

public record EnderecoResponseDTO(
        Long idEndereco,
        String cep,
        String logradouro,
        String numero,
        String bairro,
        String cidade,
        String estado,
        String complementos,
        String apelido,
        Double latitude,
        Double longitude
) {
}
