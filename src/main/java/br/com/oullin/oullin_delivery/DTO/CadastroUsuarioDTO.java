package br.com.oullin.oullin_delivery.DTO;

import br.com.oullin.oullin_delivery.repository.RestricaoAlimentarRepository;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class CadastroUsuarioDTO {

    @NotBlank(message = "O nome é Obrigatório")
    private String nome;

    @Email(message = "Insira um email válido")
    private String email;

    @NotBlank(message = "A senha é obrigatória")
    private String senha;

    private String telefone;
    private String cpf;

    private List<Long> idRestricoes;
}