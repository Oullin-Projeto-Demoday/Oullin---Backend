package br.com.oullin.oullin_delivery.DTO;

import lombok.Data;

@Data
public class CadastrarEnderecoDTO {
    private String cep;
    private String logradouro;
    private String numero;
    private String bairro;
    private String cidade;
    private String estado;
    private String complementos;
}
