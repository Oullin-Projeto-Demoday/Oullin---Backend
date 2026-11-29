package br.com.oullin.oullin_delivery.repository;

import br.com.oullin.oullin_delivery.model.Endereco;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EnderecoRepository extends JpaRepository<Endereco, Long> {

    List<Endereco> findByCep(String cep);

    // Um CEP pode ter vários endereços; número + CEP identifica um endereço específico
    Optional<Endereco> findFirstByCepAndNumero(String cep, String numero);

    boolean existsByCepAndNumero(String cep, String numero);

    List<Endereco> findByCidade(String cidade);

    List<Endereco> findByCidadeContainingIgnoreCase(String cidade);

    List<Endereco> findByBairro(String bairro);

    List<Endereco> findByComplementos(String complementos);

    List<Endereco> findByNumero(String numero);

    List<Endereco> findByEstado(String estado);

    @Query("SELECT e FROM Endereco e WHERE e.cidade = :cidade")
    List<Endereco> buscarPorCidadeCustomizada(@Param("cidade") String cidade);

    @Query("SELECT e FROM Endereco e WHERE e.estado = :estado")
    List<Endereco> buscarPorEstadoCustomizada(@Param("estado") String estado);

    boolean existsByCep(String cep);
}
