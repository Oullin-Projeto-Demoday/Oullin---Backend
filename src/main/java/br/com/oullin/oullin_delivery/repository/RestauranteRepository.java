package br.com.oullin.oullin_delivery.repository;

import br.com.oullin.oullin_delivery.model.Restaurantes;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RestauranteRepository extends JpaRepository<Restaurantes, Long> {

    Page<Restaurantes> findByAtivoTrue(Pageable pageable);

    Page<Restaurantes> findByAtivoTrueAndNomeFantasiaContainingIgnoreCase(String nomeFantasia, Pageable pageable);

    Page<Restaurantes> findByAtivoTrueAndStatus(Restaurantes.StatusOperacionais status, Pageable pageable);

    Page<Restaurantes> findByAtivoTrueAndStatusAndNomeFantasiaContainingIgnoreCase(
            Restaurantes.StatusOperacionais status, String nomeFantasia, Pageable pageable);

    Optional<Restaurantes> findByNomeFantasia(String nomeFantasia);

    Optional<Restaurantes> findByCnpj(String cnpj);

    boolean existsByCnpj(String cnpj);

    Optional<Restaurantes> findByRazaoSocial(String razaoSocial);

    Optional<Restaurantes> findByMarca(String marca);

    List<Restaurantes> findByStatus(Restaurantes.StatusOperacionais status);

    List<Restaurantes> findByEndereco_Cidade(String cidade);

    List<Restaurantes> findByEndereco_Estado(String estado);

    List<Restaurantes> findByEndereco_Bairro(String bairro);
}
