package br.com.oullin.oullin_delivery.repository;

import br.com.oullin.oullin_delivery.model.Restaurantes;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RestauranteRepository extends JpaRepository<Restaurantes, Long> {

    @Query(value = """
            SELECT DISTINCT r FROM Restaurantes r
            WHERE r.ativo = true
              AND (:status IS NULL OR r.status = :status)
              AND (:q IS NULL OR LOWER(r.nomeFantasia) LIKE LOWER(CONCAT('%', CAST(:q AS string), '%')))
              AND (:idUsuario IS NULL OR EXISTS (
                  SELECT p.idPrato FROM Pratos p
                  WHERE p.restaurante = r
                    AND NOT EXISTS (
                        SELECT i.idIngrediente FROM p.ingredientes i
                        JOIN i.restricoesAlimentares ra
                        WHERE ra.idRestricao IN (
                            SELECT ur.idRestricao FROM Usuario u
                            JOIN u.restricoesAlimentares ur
                            WHERE u.idUsuario = :idUsuario
                        )
                    )
              ))
            """,
            countQuery = """
            SELECT COUNT(DISTINCT r) FROM Restaurantes r
            WHERE r.ativo = true
              AND (:status IS NULL OR r.status = :status)
              AND (:q IS NULL OR LOWER(r.nomeFantasia) LIKE LOWER(CONCAT('%', CAST(:q AS string), '%')))
              AND (:idUsuario IS NULL OR EXISTS (
                  SELECT p.idPrato FROM Pratos p
                  WHERE p.restaurante = r
                    AND NOT EXISTS (
                        SELECT i.idIngrediente FROM p.ingredientes i
                        JOIN i.restricoesAlimentares ra
                        WHERE ra.idRestricao IN (
                            SELECT ur.idRestricao FROM Usuario u
                            JOIN u.restricoesAlimentares ur
                            WHERE u.idUsuario = :idUsuario
                        )
                    )
              ))
            """)
    Page<Restaurantes> buscarComFiltros(@Param("idUsuario") Long idUsuario,
                                        @Param("status") Restaurantes.StatusOperacionais status,
                                        @Param("q") String q,
                                        Pageable pageable);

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
