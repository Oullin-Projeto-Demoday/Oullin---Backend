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
@Table(name = "Ingrediente")
public class Ingrediente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ingrediente")
    private Long idIngrediente;

    @Column(nullable = false, unique = true, length = 100)
    private String nome;

    // Relação N:N com RestricaoAlimentar (Tabela Ingrediente_Restricao)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToMany
    @JoinTable(
            name = "Ingrediente_Restricao",
            joinColumns = @JoinColumn(name = "fk_ingrediente"),
            inverseJoinColumns = @JoinColumn(name = "fk_restricao")
    )
    private List<RestricaoAlimentar> restricoesAlimentares = new ArrayList<>();

    // Relação N:N com Pratos (Tabela Prato_Ingrediente)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToMany(mappedBy = "ingredientes")
    private List<Pratos> pratos = new ArrayList<>();
}