package br.com.oullin.oullin_delivery.repository;

import br.com.oullin.oullin_delivery.model.PerfilAlimentar;
import br.com.oullin.oullin_delivery.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PerfilAlimentarRepository extends JpaRepository<PerfilAlimentar, Long> {

    // Busca o perfil alimentar passando o objeto Usuario completo
    Optional<PerfilAlimentar> findByUsuario(Usuario usuario);

    // Busca o perfil alimentar diretamente pelo ID do usuário (fk_Usuario_id_usuario)
    Optional<PerfilAlimentar> findByUsuarioIdUsuario(Long idUsuario);

    // Busca perfis que tenham uma preferência com o nome informado (filtro)
    @Query("""
            SELECT DISTINCT p FROM PerfilAlimentar p
            JOIN p.preferenciasAlimentares pref
            WHERE LOWER(pref.nome) LIKE LOWER(CONCAT('%', :nome, '%'))
            """)
    List<PerfilAlimentar> findByPreferenciasAlimentaresNomeContainingIgnoreCase(@Param("nome") String nome);

    // Pesquisa por parte do campo procura dia
    List<PerfilAlimentar> findByProcuraDiaContainingIgnoreCase(String procuraDia);
}