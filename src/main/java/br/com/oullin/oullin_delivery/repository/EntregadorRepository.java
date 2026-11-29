package br.com.oullin.oullin_delivery.repository;

import br.com.oullin.oullin_delivery.model.Entregador;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EntregadorRepository extends JpaRepository<Entregador, Long> {

    Optional<Entregador> findByCpf(String cpf);

    boolean existsByCpf(String cpf);

    List<Entregador> findByAtivoTrue();

    List<Entregador> findByNomeContainingIgnoreCase(String nome);
}
