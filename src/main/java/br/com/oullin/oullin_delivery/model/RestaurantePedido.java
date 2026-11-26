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
@Table(name = "Restaurante_Pedido")
@IdClass(RestaurantePedido.RestaurantePedidoId.class)
public class RestaurantePedido {

    @Id
    @Column(name = "fk_Restaurantes_id_restaurante")
    private Long idRestaurante;

    @Id
    @Column(name = "fk_Pedido_id_pedido")
    private Long idPedido;

    @ManyToOne
    @JoinColumn(name = "fk_Restaurantes_id_restaurante", referencedColumnName = "id_restaurante", insertable = false, updatable = false)
    private Restaurantes restaurante;

    @ManyToOne
    @JoinColumn(name = "fk_Pedido_id_pedido", referencedColumnName = "id_pedido", insertable = false, updatable = false)
    private Pedido pedido;

    // Classe auxiliar para a Chave Composta exigida pelo JPA
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RestaurantePedidoId implements Serializable {
        private Long idRestaurante;
        private Long idPedido;

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            RestaurantePedidoId that = (RestaurantePedidoId) o;
            return Objects.equals(idRestaurante, that.idRestaurante) &&
                    Objects.equals(idPedido, that.idPedido);
        }

        @Override
        public int hashCode() {
            return Objects.hash(idRestaurante, idPedido);
        }
    }
}