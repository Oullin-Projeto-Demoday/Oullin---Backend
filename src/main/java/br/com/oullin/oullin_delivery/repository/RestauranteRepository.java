package br.com.oullin.oullin_delivery.repository;

import br.com.oullin.oullin_delivery.model.Pratos;
import br.com.oullin.oullin_delivery.model.Restaurantes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

public interface RestauranteRepository extends JpaRepository<Restaurantes, Long>{

    Optional<Restaurantes> findByNomeFantasia(String nomeFantasia);
    Optional<Restaurantes> findByCnpj(String cnpj);
    Optional<Restaurantes> findByRazaoSocial(String razaoSocial);
    Optional<Restaurantes> findByMarca(String marca);

    List<Restaurantes> findByStatusOperacionais(Restaurantes.StatusOperacionais status);
    List<Restaurantes> findByEndereco_Cidade(String cidade);

    @Query("SELECT p FROM Pratos p WHERE p NOT IN (" +
            "  SELECT p2 FROM Pratos p2 " +
            "  JOIN p2.ingredientes i " +
            "  JOIN i.restricoesAlimentares ra " +
            "  WHERE ra.nome = :valor" +
            ")")
    List<Pratos> buscarPratosSemRestricaoProibida(@Param("valor") String valor);


}
