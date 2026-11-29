package br.com.oullin.oullin_delivery.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "Pagamento")
public class Pagamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pagamento")
    private Long idPagamento;

    @Column(name = "valor_pago", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorPago;

    @Enumerated(EnumType.STRING)
    @Column(name = "metodo_pagamento", nullable = false)
    private MetodoPagamento metodo;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_pagamento", nullable = false)
    private StatusPagamento status = StatusPagamento.PROCESSANDO;

    @Column(length = 50)
    private String codigoAutorizacao;

    @Column(unique = true)
    private String transacaoGatewayId;

    @Column(length = 255)
    private String mensagemRetorno;

    // Relação com o Usuário dono do pagamento
    @ManyToOne
    @JoinColumn(name = "fk_Usuario_id_usuario", nullable = false)
    private Usuario usuario;

    // Relação com o Pedido pago
    @ManyToOne
    @JoinColumn(name = "fk_Pedido_id_pedido")
    private Pedido pedido;

    // Relação inversa com a tabela associativa de Restaurantes
    @lombok.ToString.Exclude
    @lombok.EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "pagamento", cascade = CascadeType.ALL)
    private List<RestaurantesPagamento> restaurantesPagamentos = new ArrayList<>();

    public enum MetodoPagamento {
        PIX,
        CARTAO_CREDITO,
        CARTAO_DEBITO,
        CARTEIRA_DIGITAL,
        VOUCHER
    }

    public enum StatusPagamento {
        PROCESSANDO,
        APROVADO,
        RECUSADO,
        ESTORNADO,
        CHARGEBACK
    }
}