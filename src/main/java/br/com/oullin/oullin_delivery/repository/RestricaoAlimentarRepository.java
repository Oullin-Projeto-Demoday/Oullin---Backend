package br.com.oullin.oullin_delivery.repository;

import br.com.oullin.oullin_delivery.model.RestricaoAlimentar;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RestricaoAlimentarRepository extends JpaRepository<RestricaoAlimentar, Long> {

    Optional<RestricaoAlimentar> findByNome(String nome);

    Optional<RestricaoAlimentar> findByNomeIgnoreCase(String nome);

    List<RestricaoAlimentar> findByNivelSensibilidade(RestricaoAlimentar.NivelSensibilidade nivel);

    List<RestricaoAlimentar> findByContaminacaoCruzada(Boolean contaminacao);

    // Busca por parte do nome (útil para pesquisa de restrições)
    List<RestricaoAlimentar> findByNomeContainingIgnoreCase(String nome);
}
