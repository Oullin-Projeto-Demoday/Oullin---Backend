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
@Table(name = "Pedido_Pratos")
@IdClass(PedidoPratos.PedidoPratosId.class)
public class PedidoPratos {

    @Id
    @Column(name = "fk_Pratos_id_prato")
    private Long idPrato;

    @Id
    @Column(name = "fk_Pedido_id_pedido")
    private Long idPedido;

    @ManyToOne
    @JoinColumn(name = "fk_Pratos_id_prato", referencedColumnName = "id_prato", insertable = false, updatable = false)
    private Pratos prato;

    @ManyToOne
    @JoinColumn(name = "fk_Pedido_id_pedido", referencedColumnName = "id_pedido", insertable = false, updatable = false)
    private Pedido pedido;

    // Classe auxiliar para a Chave Composta exigida pelo JPA
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PedidoPratosId implements Serializable {
        private Long idPrato;
        private Long idPedido;

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            PedidoPratosId that = (PedidoPratosId) o;
            return Objects.equals(idPrato, that.idPrato) &&
                    Objects.equals(idPedido, that.idPedido);
        }

        @Override
        public int hashCode() {
            return Objects.hash(idPrato, idPedido);
        }
    }
}