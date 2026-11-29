package br.com.oullin.oullin_delivery.DTO.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginDTO(
        @NotBlank(message = "O email é obrigatório")
        @Email(message = "Insira um email válido")
        String email,

        @NotBlank(message = "A senha é obrigatória")
        String senha
) {
}
