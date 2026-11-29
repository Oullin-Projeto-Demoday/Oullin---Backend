package br.com.oullin.oullin_delivery.DTO.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AtualizarStatusRestauranteDTO {

    @NotBlank(message = "O status é obrigatório")
    private String status;
}
