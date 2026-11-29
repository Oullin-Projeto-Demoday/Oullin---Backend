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
    @Column(name = "id_pedido")
    private Long idPedido;

    @Column(name = "valor_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorTotal;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_pedido", nullable = false)
    private StatusPedido status;

    @Column(name = "sub_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal subTotal;

    @Column(name = "valor_entrega", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorEntrega;

    @Column(name = "valor_desconto", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorDesconto;

    private LocalDateTime criadoEm;

    private LocalDateTime pagamentoEm;

    private LocalDateTime previsaoEntrega;

    private LocalDateTime despachoEm;

    private LocalDateTime entregaEm;

    @ManyToOne
    @JoinColumn(name = "fk_Usuario_id_usuario", nullable = false)
    private Usuario usuario;

    @ManyToOne
    @JoinColumn(name = "fk_restaurante", nullable = false)
    private Restaurantes restaurante;

    @ManyToOne
    @JoinColumn(name = "fk_Endereco_id_endereco")
    private Endereco enderecoEntrega;

    @ManyToOne
    @JoinColumn(name = "fk_Entregador_id_entregador")
    private Entregador entregador;

    @Column(length = 500)
    private String observacao;

    public enum StatusPedido{
        CRIADO,
        PAGAMENTO_APROVADO,
        PREPARANDO,
        EM_ROTA,
        ENTREGUE,
        CANCELADO
    }
}
