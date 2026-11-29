package br.com.oullin.oullin_delivery.DTO.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class PratoRequestDTO {

    @NotBlank(message = "O nome do prato é obrigatório")
    @Size(max = 200, message = "O nome deve ter no máximo 200 caracteres")
    private String nome;

    @NotNull(message = "O preço é obrigatório")
    @DecimalMin(value = "0.01", message = "O preço deve ser maior que zero")
    private BigDecimal preco;

    @NotNull(message = "O tempo médio de preparo é obrigatório")
    @Min(value = 1, message = "O tempo médio de preparo deve ser de no mínimo 1 minuto")
    private Integer tempoMedioPreparoMinuto;

    @Size(max = 200, message = "O tipo deve ter no máximo 200 caracteres")
    private String tipo;

    // Nomes dos ingredientes; o service faz find-or-create
    private List<String> ingredientes;

    // Nomes dos utensílios; o service faz find-or-create
    private List<String> utensilios;
}
