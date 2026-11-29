package br.com.oullin.oullin_delivery.repository;

import br.com.oullin.oullin_delivery.model.Utensilios;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UtensiliosRepository extends JpaRepository<Utensilios, Long> {

    Optional<Utensilios> findByNome(String nome);

    Optional<Utensilios> findByNomeIgnoreCase(String nome);

    List<Utensilios> findByNomeContainingIgnoreCase(String nome);
}
