package br.com.oullin.oullin_delivery.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "Restaurantes")
public class Restaurantes {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_restaurante")
    private Long idRestaurante;

    @Column(nullable = false, length = 14, unique = true)
    private String cnpj;

    @Column(length = 255)
    private String nomeFantasia;

    @Column(length = 100)
    private String razaoSocial;

    @Column(nullable = false)
    private LocalDateTime dataCadastroRestaurante;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusOperacionais status = StatusOperacionais.FECHADO;

    @Column(nullable = false)
    private Boolean aceiteTermos;

    @Column(length = 20)
    private String versaoTermos;

    @Column(nullable = false)
    private BigDecimal taxaComissaoPlataforma;

    @Column(length = 200)
    private String marca;

    // Relação com pedidos (já estava)
    @OneToMany(mappedBy = "restaurante", cascade = CascadeType.ALL)
    private List<Pedido> pedidos;

    // FALTAVA ESTA: Relação inversa com a tabela associativa de Pagamentos
    @OneToMany(mappedBy = "restaurante", cascade = CascadeType.ALL)
    private List<RestaurantesPagamento> restaurantesPagamentos;

    public enum StatusOperacionais {
        ABERTO,
        FECHADO,
        PAUSADO
    }
}