package br.com.oullin.oullin_delivery.repository;

import br.com.oullin.oullin_delivery.model.PreferenciaAlimentar;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PreferenciaAlimentarRepository extends JpaRepository<PreferenciaAlimentar, Long> {

    Optional<PreferenciaAlimentar> findByNomeIgnoreCase(String nome);

    // Busca por parte do nome (útil para o filtro de preferências)
    List<PreferenciaAlimentar> findByNomeContainingIgnoreCase(String nome);
}
