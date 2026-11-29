package br.com.oullin.oullin_delivery.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UsuarioEnderecoId implements Serializable {
    private Long idUsuario;
    private Long idEndereco;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UsuarioEnderecoId that = (UsuarioEnderecoId) o;
        return Objects.equals(idUsuario, that.idUsuario) &&
                Objects.equals(idEndereco, that.idEndereco);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idUsuario, idEndereco);
    }
}