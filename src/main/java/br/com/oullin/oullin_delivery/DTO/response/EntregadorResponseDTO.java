package br.com.oullin.oullin_delivery.DTO.response;

import java.time.LocalDate;

public record EntregadorResponseDTO(
        Long idEntregador,
        String nome,
        String sobrenome,
        String cpf,
        LocalDate dataNascimento,
        boolean ativo,
        String fotoUrl,
        EnderecoResponseDTO endereco
) {
}
