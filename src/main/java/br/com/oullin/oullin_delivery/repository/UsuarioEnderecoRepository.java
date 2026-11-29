package br.com.oullin.oullin_delivery.repository;

import br.com.oullin.oullin_delivery.model.UsuarioEndereco;
import br.com.oullin.oullin_delivery.model.UsuarioEnderecoId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioEnderecoRepository extends JpaRepository<UsuarioEndereco, UsuarioEnderecoId> {

    boolean existsByIdUsuarioAndIdEndereco(Long idUsuario, Long idEndereco);
}