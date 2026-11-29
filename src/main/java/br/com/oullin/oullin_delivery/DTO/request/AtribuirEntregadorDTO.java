package br.com.oullin.oullin_delivery.DTO.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AtribuirEntregadorDTO {

    @NotNull(message = "O ID do entregador é obrigatório")
    private Long idEntregador;
}
