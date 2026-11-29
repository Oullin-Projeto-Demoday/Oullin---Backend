package br.com.oullin.oullin_delivery.DTO.response;

import java.util.List;

public record PerfilAlimentarResponseDTO(
        Long idPerfilAlimentar,
        String procuraDia,
        List<PreferenciaAlimentarResponseDTO> preferenciasAlimentares,
        Long idUsuario
) {
}
