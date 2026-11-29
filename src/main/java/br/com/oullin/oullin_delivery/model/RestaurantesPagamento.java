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
@Table(name = "Restaurantes_Pagamento")
@IdClass(RestaurantesPagamentoId.class)
public class RestaurantesPagamento {

    @Id
    @Column(name = "fk_Restaurantes_id_restaurante")
    private Long idRestaurante;

    @Id
    @Column(name = "fk_Pagamento_id_pagamento")
    private Long idPagamento;

    @ManyToOne
    @JoinColumn(name = "fk_Restaurantes_id_restaurante", referencedColumnName = "id_restaurante", insertable = false, updatable = false)
    private Restaurantes restaurante;

    @ManyToOne
    @JoinColumn(name = "fk_Pagamento_id_pagamento", referencedColumnName = "id_pagamento", insertable = false, updatable = false)
    private Pagamento pagamento;


}