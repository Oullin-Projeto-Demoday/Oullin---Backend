package br.com.oullin.oullin_delivery.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "Usuario_Restricao_Alimentar")
@IdClass(UsuarioRestricaoAlimentar.UsuarioRestricaoId.class)
public class UsuarioRestricaoAlimentar {

    @Id
    @Column(name = "fk_Usuario_id_usuario")
    private Long idUsuario;

    @Id
    @Column(name = "fk_Restricao_Alimentar_id_restricao_alimentar")
    private Long idRestricaoAlimentar;

    @ManyToOne
    @JoinColumn(name = "fk_Usuario_id_usuario", referencedColumnName = "id_usuario", insertable = false, updatable = false)
    private Usuario usuario;

    @ManyToOne
    @JoinColumn(name = "fk_Restricao_Alimentar_id_restricao_alimentar", referencedColumnName = "id_restricao_alimentar", insertable = false, updatable = false)
    private RestricaoAlimentar restricaoAlimentar;

    // Classe auxiliar para a Chave Composta exigida pelo JPA
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class UsuarioRestricaoId implements Serializable {
        private Long idUsuario;
        private Long idRestricaoAlimentar;

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            UsuarioRestricaoId that = (UsuarioRestricaoId) o;
            return Objects.equals(idUsuario, that.idUsuario) &&
                    Objects.equals(idRestricaoAlimentar, that.idRestricaoAlimentar);
        }

        @Override
        public int hashCode() {
            return Objects.hash(idUsuario, idRestricaoAlimentar);
        }
    }
}