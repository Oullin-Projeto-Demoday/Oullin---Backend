package br.com.oullin.oullin_delivery.DTO;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class RestricaoAlimentarDTO {

    @NotEmpty(message = "Informe pelo menos uma restrição alimentar")
    private List<@Size(max = 100, message = "Cada restrição deve ter no máximo 100 caracteres") String> nomesRestricoes;

    private String nivelSensibilidade;

    private boolean contaminacaoCruzada;

    @Size(max = 500, message = "A descrição deve ter no máximo 500 caracteres")
    private String descricao;
}
