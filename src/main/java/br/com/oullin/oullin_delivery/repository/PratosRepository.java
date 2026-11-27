package br.com.oullin.oullin_delivery.repository;

import br.com.oullin.oullin_delivery.model.Pratos;

import org.springframework.data.domain.Example;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface PratosRepository extends JpaRepository<Pratos, Long> {

    Optional<Pratos> findByIdPrato(Long idPrato);


    @Query("SELECT p FROM Pratos p JOIN p.ingredientes i JOIN i.restricoesAlimentares ra WHERE ra.nome <> :valor")
    List<Pratos> filtroPratos(String valor);

    List<Pratos> findByNomeContainingIgnoreCase(String nome);

    // Buscar pratos mais baratos ou com preço menor que um limite
    List<Pratos> findByPrecoLessThanEqual(BigDecimal precoMaximo);

    // Buscar pratos dentro de uma faixa de preço (entre X e Y)
    List<Pratos> findByPrecoBetween(BigDecimal precoMinimo, BigDecimal precoMaximo);

    // Buscar pratos mais rápidos de preparar (ex: até 30 minutos)
    List<Pratos> findByTempoMedioPreparoMinutoLessThanEqual(Integer minutos);
}
