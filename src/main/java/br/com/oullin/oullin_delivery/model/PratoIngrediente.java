package br.com.oullin.oullin_delivery.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "Prato_Ingrediente")
@IdClass(PratoIngredienteId.class)
public class PratoIngrediente {

    @Id
    @Column(name = "fk_prato")
    private Long idPrato;

    @Id
    @Column(name = "fk_ingrediente")
    private Long idIngrediente;

    @ManyToOne
    @JoinColumn(name = "fk_prato", referencedColumnName = "id_prato", insertable = false, updatable = false)
    private Pratos prato;

    @ManyToOne
    @JoinColumn(name = "fk_ingrediente", referencedColumnName = "id_ingrediente", insertable = false, updatable = false)
    private Ingrediente ingrediente;

}