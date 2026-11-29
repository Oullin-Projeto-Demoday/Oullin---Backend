package br.com.oullin.oullin_delivery.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "Usuario_Endereco")
@IdClass(UsuarioEnderecoId.class)
public class UsuarioEndereco {

    @Id
    @Column(name = "fk_Usuario_id_usuario")
    private Long idUsuario;

    @Id
    @Column(name = "fk_Endereco_id_endereco")
    private Long idEndereco;

    @ManyToOne
    @JoinColumn(name = "fk_Usuario_id_usuario", referencedColumnName = "id_usuario", insertable = false, updatable = false)
    private Usuario usuario;

    @ManyToOne
    @JoinColumn(name = "fk_Endereco_id_endereco", referencedColumnName = "id_endereco", insertable = false, updatable = false)
    private Endereco endereco;


}