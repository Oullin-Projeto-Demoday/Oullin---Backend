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
@Table(name = "Ingrediente_Restricao")
@IdClass(IngredienteRestricao.IngredienteRestricaoId.class)
public class IngredienteRestricao {

    @Id
    @Column(name = "fk_ingrediente")
    private Long idIngrediente;

    @Id
    @Column(name = "fk_restricao")
    private Long idRestricao;

    @ManyToOne
    @JoinColumn(name = "fk_ingrediente", referencedColumnName = "id_ingrediente", insertable = false, updatable = false)
    private Ingrediente ingrediente;

    @ManyToOne
    @JoinColumn(name = "fk_restricao", referencedColumnName = "id_restricao_alimentar", insertable = false, updatable = false)
    private RestricaoAlimentar restricaoAlimentar;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class IngredienteRestricaoId implements Serializable {
        private Long idIngrediente;
        private Long idRestricao;

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            IngredienteRestricaoId that = (IngredienteRestricaoId) o;
            return Objects.equals(idIngrediente, that.idIngrediente) &&
                    Objects.equals(idRestricao, that.idRestricao);
        }
        @Override
        public int hashCode() {
            return Objects.hash(idIngrediente, idRestricao);
        }
    }
}