package br.com.oullin.oullin_delivery.repository;

import br.com.oullin.oullin_delivery.model.Notificacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificacaoRepository extends JpaRepository<Notificacao, Long> {

    List<Notificacao> findByUsuario_IdUsuarioOrderByHorarioEnvioDesc(Long idUsuario);

    List<Notificacao> findByUsuario_IdUsuarioAndLidoFalseOrderByHorarioEnvioDesc(Long idUsuario);

    long countByUsuario_IdUsuarioAndLidoFalse(Long idUsuario);

    List<Notificacao> findByRestaurante_IdRestauranteOrderByHorarioEnvioDesc(Long idRestaurante);

    List<Notificacao> findByRestaurante_IdRestauranteAndLidoFalseOrderByHorarioEnvioDesc(Long idRestaurante);

    long countByRestaurante_IdRestauranteAndLidoFalse(Long idRestaurante);
}