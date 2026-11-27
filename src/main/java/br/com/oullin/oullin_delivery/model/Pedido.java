package br.com.oullin.oullin_delivery.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "Pedido")

public class Pedido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPedido;

    @Column(nullable = false)
    private BigDecimal valorTotal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusPedido status;

    @Column(nullable = false)
    private BigDecimal subTotal;

    @Column(nullable = false)
    private BigDecimal valorEntrega;

    @Column(nullable = false)
    private BigDecimal valorDesconto;

    private LocalDateTime criadoEm;

    private LocalDateTime pagamentoEm;

    private LocalDateTime previsaoEntrega;

    private LocalDateTime despachoEm;

    private LocalDateTime entregaEm;

    @ManyToOne
    @JoinColumn(name = "fk_Usuario_id_usuario", nullable = false)
    private Usuario usuarioId;

    @ManyToOne
    @JoinColumn(name = "fk_restaurante", nullable = false)
    private Restaurantes restaurante;

    public enum StatusPedido{
        CRIADO,
        PAGAMENTOA_PROVADO,
        PREPARANDO,
        EM_ROTA,
        ENTREGUE,
        CANCELADO
    }
}
