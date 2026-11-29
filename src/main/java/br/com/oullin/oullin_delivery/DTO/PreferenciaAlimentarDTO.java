package br.com.oullin.oullin_delivery.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PreferenciaAlimentarDTO {

    private Long idPreferenciaAlimentar;

    @NotBlank(message = "O nome da preferência alimentar é obrigatório")
    @Size(max = 100, message = "O nome da preferência alimentar deve ter no máximo 100 caracteres")
    private String nome;
}
