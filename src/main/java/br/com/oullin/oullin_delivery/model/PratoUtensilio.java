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
@Table(name = "Prato_Utensilio")
@IdClass(PratoUtensilio.PratoUtensilioId.class)
public class PratoUtensilio {

    @Id
    @Column(name = "fk_prato")
    private Long idPrato;

    @Id
    @Column(name = "fk_utensilio")
    private Long idUtensilio;

    @ManyToOne
    @JoinColumn(name = "fk_prato", referencedColumnName = "id_prato", insertable = false, updatable = false)
    private Pratos prato;

    @ManyToOne
    @JoinColumn(name = "fk_utensilio", referencedColumnName = "id_utensilio", insertable = false, updatable = false)
    private Utensilios utensilio;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PratoUtensilioId implements Serializable {
        private Long idPrato;
        private Long idUtensilio;

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            PratoUtensilioId that = (PratoUtensilioId) o;
            return Objects.equals(idPrato, that.idPrato) &&
                    Objects.equals(idUtensilio, that.idUtensilio);
        }
        @Override
        public int hashCode() {
            return Objects.hash(idPrato, idUtensilio);
        }
    }
}