package br.com.oullin.oullin_delivery.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "Pratos")
public class Pratos {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_prato")
    private Long idPrato;

    @Column(length = 200)
    private String nome;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    @JdbcTypeCode(SqlTypes.VARBINARY)
    @Column(name = "foto", nullable = true)
    private byte[] foto;


    @Column(name = "tempo_medio_preparo_minuto", nullable = false)
    private Integer tempoMedioPreparoMinuto;

    @Column(length = 200)
    private String tipo;

    // Relação N:1 com Restaurantes
    @ManyToOne
    @JoinColumn(name = "fk_Restaurantes_id_restaurante", nullable = false)
    private Restaurantes restaurante;

    // Relação N:N com Ingredientes (Tabela Prato_Ingrediente)
    @ManyToMany
    @JoinTable(
            name = "Prato_Ingrediente",
            joinColumns = @JoinColumn(name = "fk_prato"),
            inverseJoinColumns = @JoinColumn(name = "fk_ingrediente")
    )
    private List<Ingrediente> ingredientes = new ArrayList<>();

    // Relação N:N com Utensílios (Tabela Prato_Utensilio)
    @ManyToMany
    @JoinTable(
            name = "Prato_Utensilio",
            joinColumns = @JoinColumn(name = "fk_prato"),
            inverseJoinColumns = @JoinColumn(name = "fk_utensilio")
    )
    private List<Utensilios> utensilios = new ArrayList<>();
}