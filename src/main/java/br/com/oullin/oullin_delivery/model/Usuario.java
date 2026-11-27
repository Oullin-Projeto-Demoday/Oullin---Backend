package br.com.oullin.oullin_delivery.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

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

    enum ProvedorLogin{
        Local, Google, Facebook
    }
}
