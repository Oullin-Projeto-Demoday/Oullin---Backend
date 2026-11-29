package br.com.oullin.oullin_delivery.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "Restricao_Alimentar")
public class RestricaoAlimentar {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_restricao_alimentar")
    private Long idRestricao;

    @Column(nullable = false, unique = true, length = 100)
    private String nome;

    // ESSENCIAL: Garante que o Enum seja salvo como String no banco
    @Enumerated(EnumType.STRING)
    @Column(name = "nivel_sensibilidade", nullable = true)
    private NivelSensibilidade nivelSensibilidade;

    @Column(name = "contaminacao_cruzada", nullable = true)
    private Boolean contaminacaoCruzada;

    // Garante que o Hibernate busque exatamente a coluna 'descrição' com acento do SQL
    @Column(name = "descricao", columnDefinition = "TEXT")
    private String descricao;

    // Relacionamento N:N com Ingrediente
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToMany(mappedBy = "restricoesAlimentares")
    private List<Ingrediente> ingredientes = new ArrayList<>();

    // Opcional: Relacionamento N:N inverso com Usuario (mapeando a tabela Usuario_Restricao_Alimentar)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToMany(mappedBy = "restricoesAlimentares")
    private List<Usuario> usuarios = new ArrayList<>();

    public enum NivelSensibilidade {
        Severa_Anafixalia_Celiaca,
        Intolerância_Moderada,
        Preferência_Alimentar
    }
}