package br.com.oullin.oullin_delivery.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "Prato_Ingrediente")
@IdClass(PratoIngredienteId.class)
public class PratoIngrediente {

    @Id
    @Column(name = "fk_prato")
    private Long fkPrato;

    @Id
    @Column(name = "fk_ingrediente")
    private Long fkIngrediente;
}