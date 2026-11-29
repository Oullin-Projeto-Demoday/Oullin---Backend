package br.com.oullin.oullin_delivery.DTO.response;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record UsuarioResponseDTO(
        Long idUsuario,
        String nome,
        String sobrenome,
        String email,
        String cpf,
        String telefone,
        LocalDate dataNascimento,
        boolean ativo,
        String provedorLogin,
        String fotoUrl,
        LocalDateTime dataCadastro
) {
}
