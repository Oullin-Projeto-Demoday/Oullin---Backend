package br.com.oullin.oullin_delivery.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "Pedido_Pratos")
@IdClass(PedidoPratosId.class)
public class PedidoPratos {

    @Id
    @Column(name = "fk_Pratos_id_prato")
    private Long idPrato;

    @Id
    @Column(name = "fk_Pedido_id_pedido")
    private Long idPedido;

    @Column(nullable = false)
    private Integer quantidade;

    @Column(name = "preco_unitario", nullable = false, precision = 10, scale = 2)
    private BigDecimal precoUnitario;

    @ManyToOne
    @JoinColumn(name = "fk_Pratos_id_prato", referencedColumnName = "id_prato", insertable = false, updatable = false)
    private Pratos prato;

    @ManyToOne
    @JoinColumn(name = "fk_Pedido_id_pedido", referencedColumnName = "id_pedido", insertable = false, updatable = false)
    private Pedido pedido;

    // Classe auxiliar para a Chave Composta exigida pelo JPA

}