package br.com.oullin.oullin_delivery.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PratoIngredienteId implements Serializable {
    private Long idPrato;
    private Long idIngrediente;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PratoIngredienteId that = (PratoIngredienteId) o;
        return Objects.equals(idPrato, that.idPrato) &&
                Objects.equals(idIngrediente, that.idIngrediente);
    }
    @Override
    public int hashCode() {
        return Objects.hash(idPrato, idIngrediente);
    }
}