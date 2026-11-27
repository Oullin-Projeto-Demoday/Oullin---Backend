package br.com.oullin.oullin_delivery.repository;

import br.com.oullin.oullin_delivery.model.UsuarioEndereco;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioEnderecoRepository extends JpaRepository<UsuarioEndereco, UsuarioEndereco.UsuarioEnderecoId> {

    // Verifica se já existe o vínculo entre este usuário e este endereço
    boolean existsByIdUsuarioAndIdEndereco(Long idUsuario, Long idEndereco);
}