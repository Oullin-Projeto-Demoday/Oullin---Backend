package br.com.oullin.oullin_delivery.repository;

import br.com.oullin.oullin_delivery.model.Comentario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ComentarioRepository extends JpaRepository<Comentario, Long> {

    List<Comentario> findByRestaurante_IdRestauranteOrderByDataEnvioDesc(Long idRestaurante);

    Optional<Comentario> findByPedido_IdPedido(Long idPedido);

    boolean existsByPedido_IdPedido(Long idPedido);

    @Query("SELECT AVG(c.nota) FROM Comentario c WHERE c.restaurante.idRestaurante = :idRestaurante")
    Double mediaNotasPorRestaurante(@Param("idRestaurante") Long idRestaurante);

    long countByRestaurante_IdRestaurante(Long idRestaurante);
}
