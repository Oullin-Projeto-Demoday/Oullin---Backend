package br.com.oullin.oullin_delivery.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UsuarioRestricaoAlimentarId implements Serializable {
    private Long idUsuario;
    private Long idRestricaoAlimentar;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UsuarioRestricaoAlimentarId that = (UsuarioRestricaoAlimentarId) o;
        return Objects.equals(idUsuario, that.idUsuario) &&
                Objects.equals(idRestricaoAlimentar, that.idRestricaoAlimentar);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idUsuario, idRestricaoAlimentar);
    }
}