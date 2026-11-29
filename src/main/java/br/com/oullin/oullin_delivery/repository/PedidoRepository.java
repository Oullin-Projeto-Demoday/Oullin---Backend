package br.com.oullin.oullin_delivery.repository;

import br.com.oullin.oullin_delivery.model.Pedido;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    List<Pedido> findByUsuario_IdUsuarioOrderByCriadoEmDesc(Long idUsuario);

    Page<Pedido> findByUsuario_IdUsuarioOrderByCriadoEmDesc(Long idUsuario, Pageable pageable);

    List<Pedido> findByEntregador_IdEntregadorOrderByCriadoEmDesc(Long idEntregador);

    List<Pedido> findByRestaurante_IdRestaurante(Long idRestaurante);

    List<Pedido> findByRestaurante_IdRestauranteAndStatus(Long idRestaurante, Pedido.StatusPedido status);

    @Query("SELECT p FROM Pedido p WHERE p.restaurante.idRestaurante = :idRestaurante AND p.status <> :entregue AND p.status <> :cancelado")
    List<Pedido> buscarPedidosAtivosDoRestaurante(@Param("idRestaurante") Long idRestaurante,
                                                  @Param("entregue") Pedido.StatusPedido entregue,
                                                  @Param("cancelado") Pedido.StatusPedido cancelado);

    default List<Pedido> buscarPedidosAtivosDoRestaurante(Long idRestaurante) {
        return buscarPedidosAtivosDoRestaurante(idRestaurante,
                Pedido.StatusPedido.ENTREGUE,
                Pedido.StatusPedido.CANCELADO);
    }
}
