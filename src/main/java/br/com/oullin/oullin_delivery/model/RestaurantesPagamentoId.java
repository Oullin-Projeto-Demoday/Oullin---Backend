package br.com.oullin.oullin_delivery.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RestaurantesPagamentoId implements Serializable {
    private Long idRestaurante;
    private Long idPagamento;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RestaurantesPagamentoId that = (RestaurantesPagamentoId) o;
        return Objects.equals(idRestaurante, that.idRestaurante) &&
                Objects.equals(idPagamento, that.idPagamento);
    }
    @Override
    public int hashCode() {
        return Objects.hash(idRestaurante, idPagamento);
    }
}