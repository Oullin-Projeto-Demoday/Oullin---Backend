package br.com.oullin.oullin_delivery.repository;

import br.com.oullin.oullin_delivery.model.PedidoPratos;
import br.com.oullin.oullin_delivery.model.PedidoPratosId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PedidoPratosRepository extends JpaRepository<PedidoPratos, PedidoPratosId> {

    List<PedidoPratos> findByIdPedido(Long idPedido);

    void deleteByIdPedido(Long idPedido);
}
