package br.com.oullin.oullin_delivery.DTO;

import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class PerfilAlimentarDTO {

    // Suporta múltiplos valores de preferências alimentares
    private List<@Size(max = 100, message = "Cada preferência alimentar deve ter no máximo 100 caracteres") String> preferenciasAlimentares;

    @Size(max = 200, message = "O campo procura dia deve ter no máximo 200 caracteres")
    private String procuraDia;

    // Opcional: também pode ser informado no corpo; o service valida se nenhum ID for enviado
    private Long idUsuario;
}
