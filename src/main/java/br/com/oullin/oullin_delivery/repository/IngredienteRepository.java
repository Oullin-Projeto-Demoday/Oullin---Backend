package br.com.oullin.oullin_delivery.repository;

import br.com.oullin.oullin_delivery.model.Ingrediente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface IngredienteRepository extends JpaRepository<Ingrediente, Long> {


    List<Ingrediente> findByNomeIsContainingIgnoreCase(String nome);

    @Override
    Optional<Ingrediente> findById(Long aLong);


}
