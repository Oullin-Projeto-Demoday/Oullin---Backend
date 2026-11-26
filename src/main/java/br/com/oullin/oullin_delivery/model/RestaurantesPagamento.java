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
@IdClass(RestaurantesPagamento.RestaurantesPagamentoId.class)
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

    // Classe auxiliar para a Chave Composta exigida pelo JPA
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RestaurantesPagamentoId implements Serializable {
        private Long idRestaurante;
        private Long idPagamento;

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            RestaurantesPagamentoId that = (RestaurantesPagamentoId) o;
            return Objects.equals(idRestaurante, that.idRestaurante) &&
                    Objects.equals(idPagamento, that.idPagamento);
        }

        @Override
        public int hashCode() {
            return Objects.hash(idRestaurante, idPagamento);
        }
    }
}