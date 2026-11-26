package br.com.oullin.oullin_delivery.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PratoIngredienteId implements Serializable {
    private Long fkPrato;
    private Long fkIngrediente;
}