package br.com.oullin.oullin_delivery.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "Ingrediente_Restricao")
@IdClass(IngredienteRestricaoId.class)
public class IngredienteRestricao {

    @Id
    @Column(name = "fk_ingrediente")
    private Long fkIngrediente;

    @Id
    @Column(name = "fk_restricao")
    private Long fkRestricao;
}