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

    // 1. Buscar endereço exato pelo CEP (Útil para preenchimento automático no cadastro)
    Optional<Endereco> findByCep(String cep);

    // 2. Filtrar endereços por Cidade (Passando uma String)
    List<Endereco> findByCidade(String cidade);

    // 3. Filtrar endereços por Cidade ignorando maiúsculas/minúsculas e aceitando partes do nome
    List<Endereco> findByCidadeContainingIgnoreCase(String cidade);

    // 4. Filtrar endereços por Bairro
    List<Endereco> findByBairro(String bairro);

    // 5. Filtrar por Estado (Navegando no relacionamento se Estado for uma entidade ou objeto)
    // Se a sua classe Endereco tiver um objeto 'Estado estado' ou atributo 'idEstado':
    List<Endereco> findByEstado_IdEstado(Long idEstado);

    // 6. Consulta personalizada com @Query para buscar por Cidade (caso queira usar SQL/JPQL explícito)
    @Query("SELECT e FROM Endereco e WHERE e.cidade = :cidade")
    List<Endereco> buscarPorCidadeCustomizada(@Param("cidade") String cidade);

    @Query("SELECT e FROM Endereco e WHERE e.estado = :estado")
    List<Endereco> buscarPorEstadoCustomizada(@Param("estado") String estado);


}