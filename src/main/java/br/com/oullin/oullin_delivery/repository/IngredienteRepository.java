package br.com.oullin.oullin_delivery.repository;

import br.com.oullin.oullin_delivery.model.Ingrediente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IngredienteRepository extends JpaRepository<Ingrediente, Long> {

    Optional<Ingrediente> findByNome(String nome);

    Optional<Ingrediente> findByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCase(String nome);

    List<Ingrediente> findByNomeIsContainingIgnoreCase(String nome);

    List<Ingrediente> findByNomeContainingIgnoreCase(String nome);

    // Ingredientes que possuem determinada restrição alimentar (ex.: "Glúten")
    @Query("""
            SELECT DISTINCT i FROM Ingrediente i
            JOIN i.restricoesAlimentares r
            WHERE LOWER(r.nome) LIKE LOWER(CONCAT('%', :nome, '%'))
            """)
    List<Ingrediente> findByRestricoesAlimentaresNomeContainingIgnoreCase(@Param("nome") String nome);
}
