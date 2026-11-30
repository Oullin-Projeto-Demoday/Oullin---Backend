package br.com.oullin.oullin_delivery.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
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

    @JdbcTypeCode(SqlTypes.VARBINARY)
    @Column(name = "foto", nullable = true)
    private byte[] foto;

    @Column(name = "nome_fantasia", length = 255)
    private String nomeFantasia;

    @Column(name = "razao_social", length = 100)
    private String razaoSocial;

    @Column(name = "data_cadastro", nullable = false)
    private LocalDateTime dataCadastroRestaurante;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_operacionais", nullable = false)
    private StatusOperacionais status = StatusOperacionais.FECHADO;

    @Column(nullable = false)
    private boolean ativo;

    @Column(name = "aceite_termos", nullable = false)
    private Boolean aceiteTermos;

    @Column(name = "versao_termos", length = 20)
    private String versaoTermos;

    @Column(name = "taxa_comissao_plataforma", nullable = false, precision = 5, scale = 2)
    private BigDecimal taxaComissaoPlataforma;

    @Column(length = 200)
    private String marca;

    @Column(name = "taxa_entrega", precision = 10, scale = 2)
    private BigDecimal taxaEntrega = BigDecimal.ZERO;

    @Column(name = "tempo_entrega_minuto")
    private Integer tempoEntregaMinuto;

    @Column(name = "pedido_minimo", precision = 10, scale = 2)
    private BigDecimal pedidoMinimo;

    @Column(name = "avaliacao_media", precision = 3, scale = 2)
    private BigDecimal avaliacaoMedia;

    @Column(name = "total_avaliacoes")
    private Integer totalAvaliacoes = 0;

    // Relação N:1 com Endereco (fk_Endereco_id_endereco)
    @ManyToOne
    @JoinColumn(name = "fk_Endereco_id_endereco")
    private Endereco endereco;

    // Relação com pedidos (inicializada para evitar NullPointerException)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "restaurante", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Pedido> pedidos = new ArrayList<>();

    // Relação com a tabela associativa de Pagamentos
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "restaurante", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RestaurantesPagamento> restaurantesPagamentos = new ArrayList<>();

    public enum StatusOperacionais {
        ABERTO,
        FECHADO,
        PAUSADO
    }
}