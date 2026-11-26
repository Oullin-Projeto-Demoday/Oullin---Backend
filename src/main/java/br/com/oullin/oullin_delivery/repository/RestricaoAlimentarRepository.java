package br.com.oullin.oullin_delivery.repository;

import br.com.oullin.oullin_delivery.model.RestricaoAlimentar;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RestricaoAlimentarRepository extends JpaRepository<RestricaoAlimentar, Long> {

    Optional<RestricaoAlimentar> findByNome(String nome);

    // Busca por parte do nome (caso queira criar um campo de pesquisa de restrições)
    List<RestricaoAlimentar> findByNomeContainingIgnoreCase(String nome);
}
