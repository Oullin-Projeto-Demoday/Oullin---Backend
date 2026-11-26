package br.com.oullin.oullin_delivery.repository;

import br.com.oullin.oullin_delivery.model.Notificacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificacaoRepository extends JpaRepository<Notificacao, Long> {

    // 1. Buscar todas as notificações de um restaurante, da mais recente para a mais antiga
    List<Notificacao> findByRestaurante_IdRestauranteOrderByHorarioEnvioDesc(Long idRestaurante);

    // 2. Buscar apenas as notificações NÃO LIDAS (lido = false) de um restaurante
    List<Notificacao> findByRestaurante_IdRestauranteAndLidoFalseOrderByHorarioEnvioDesc(Long idRestaurante);

    // 3. Contar quantas notificações não lidas o restaurante tem
    long countByRestaurante_IdRestauranteAndLidoFalse(Long idRestaurante);
}