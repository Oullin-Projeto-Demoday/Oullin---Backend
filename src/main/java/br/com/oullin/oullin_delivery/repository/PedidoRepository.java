package br.com.oullin.oullin_delivery.repository;

import br.com.oullin.oullin_delivery.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    // 1. Buscar todos os pedidos de um restaurante específico (Painel do Restaurante)
    List<Pedido> findByRestaurante_IdRestaurante(Long idRestaurante);

    // 2. Buscar pedidos de um restaurante filtrados por status
    // (Ex: Ver apenas os pedidos "PENDENTE" ou "PREPARANDO" na cozinha)
    List<Pedido> findByRestaurante_IdRestauranteAndStatus(Long idRestaurante, String status);

    // 3. Buscar pedidos em andamento de um restaurante (Excluindo os concluídos e cancelados)
    @Query(value = "SELECT p FROM Pedido p WHERE p.restaurante.idRestaurante = :idRestaurante AND p.status NOT IN ('CONCLUIDO', 'CANCELADO')")
    List<Pedido> buscarPedidosAtivosDoRestaurante(@Param("idRestaurante") Long idRestaurante);
}