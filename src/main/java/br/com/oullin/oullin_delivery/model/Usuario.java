package br.com.oullin.oullin_delivery.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "Usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idUsuario;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, length = 255)
    private String sobrenome;

    @Column(nullable = false)
    private LocalDate dataNascimento;

    @Column(nullable = false, length = 11, unique = true)
    private String cpf;

    @Column(nullable = false, length = 15)
    private String telefone;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(name = "provider_id", unique = true, length = 100)
    private String providerId;

    @Enumerated(EnumType.STRING)
    @Column(name = "provedorLogin", nullable = false)
    private ProvedorLogin provedorLogin = ProvedorLogin.Local;

    @Column(nullable = false)
    private LocalDateTime dataCadastroUsuario;

    @Column(nullable = false)
    private String senha;

    @ManyToMany
    @JoinTable(
            name = "usuario_endereco",
            joinColumns = @JoinColumn(name = "fk_Usuario_id_usuario"),     // FK que aponta para o usuári
            inverseJoinColumns = @JoinColumn(name = "fk_Endereco_id_endereco") // FK que aponta para o endereço
    )
    private List<Endereco> enderecos = new ArrayList<>();

    public enum ProvedorLogin {
        Local, Google, Facebook
    }
}