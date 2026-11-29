package br.com.oullin.oullin_delivery.repository;

import br.com.oullin.oullin_delivery.model.RestaurantesPagamento;
import br.com.oullin.oullin_delivery.model.RestaurantesPagamentoId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RestaurantesPagamentoRepository extends JpaRepository<RestaurantesPagamento, RestaurantesPagamentoId> {

    List<RestaurantesPagamento> findByIdRestaurante(Long idRestaurante);

    List<RestaurantesPagamento> findByIdPagamento(Long idPagamento);

    boolean existsByIdRestauranteAndIdPagamento(Long idRestaurante, Long idPagamento);
}
