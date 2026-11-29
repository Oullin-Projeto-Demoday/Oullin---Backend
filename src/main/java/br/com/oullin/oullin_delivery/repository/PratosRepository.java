package br.com.oullin.oullin_delivery.repository;

import br.com.oullin.oullin_delivery.model.Pratos;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface PratosRepository extends JpaRepository<Pratos, Long> {

    Optional<Pratos> findByIdPrato(Long idPrato);

    List<Pratos> findByRestaurante_IdRestaurante(Long idRestaurante);

    // Pratos que NÃO possuem nenhum ingrediente com a restrição informada
    @Query("""
            SELECT p FROM Pratos p
            WHERE NOT EXISTS (
                SELECT 1 FROM p.ingredientes i
                JOIN i.restricoesAlimentares ra
                WHERE LOWER(ra.nome) = LOWER(:valor)
            )
            """)
    List<Pratos> filtroPratos(@Param("valor") String valor);

    List<Pratos> findByNomeContainingIgnoreCase(String nome);

    // Buscar pratos mais baratos ou com preço menor que um limite
    List<Pratos> findByPrecoLessThanEqual(BigDecimal precoMaximo);

    // Buscar pratos dentro de uma faixa de preço (entre X e Y)
    List<Pratos> findByPrecoBetween(BigDecimal precoMinimo, BigDecimal precoMaximo);

    // Buscar pratos mais rápidos de preparar (ex: até 30 minutos)
    List<Pratos> findByTempoMedioPreparoMinutoLessThanEqual(Integer minutos);

    // Filtro por ingrediente (ex.: pratos com "queijo")
    @Query("""
            SELECT DISTINCT p FROM Pratos p
            JOIN p.ingredientes i
            WHERE LOWER(i.nome) LIKE LOWER(CONCAT('%', :nome, '%'))
            """)
    List<Pratos> findByIngredientesNomeContainingIgnoreCase(@Param("nome") String nome);

    // Filtro por utensílio (ex.: pratos que usam "garfo")
    @Query("""
            SELECT DISTINCT p FROM Pratos p
            JOIN p.utensilios u
            WHERE LOWER(u.nome) LIKE LOWER(CONCAT('%', :nome, '%'))
            """)
    List<Pratos> findByUtensiliosNomeContainingIgnoreCase(@Param("nome") String nome);
}
