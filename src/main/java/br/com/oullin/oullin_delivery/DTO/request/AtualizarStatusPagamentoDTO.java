package br.com.oullin.oullin_delivery.DTO.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AtualizarStatusPagamentoDTO {

    @NotBlank(message = "O status é obrigatório")
    private String status;
}
