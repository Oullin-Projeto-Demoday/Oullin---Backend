package br.com.oullin.oullin_delivery.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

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
    @Column(name = "id_usuario")
    private Long idUsuario;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, length = 255)
    private String sobrenome;

    @JdbcTypeCode(SqlTypes.VARBINARY)
    @Column(name = "foto", nullable = true)
    private byte[] foto;

    @Column(name = "data_nascimento", nullable = false)
    private LocalDate dataNascimento;

    @Column(nullable = false, length = 11, unique = true)
    private String cpf;

    @Column(nullable = false, length = 15)
    private String telefone;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(nullable = false)
    private boolean ativo;

    @Column(name = "provider_id", unique = true, length = 100)
    private String providerId;

    @Enumerated(EnumType.STRING)
    @Column(name = "provedor_login", nullable = false)
    private ProvedorLogin provedorLogin = ProvedorLogin.Local;

    @Column(name = "data_cadastro", nullable = false)
    private LocalDateTime dataCadastroUsuario;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String senha;

    // --- RELACIONAMENTO 1:1 COM PERFIL ALIMENTAR ---
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToOne(mappedBy = "usuario", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private PerfilAlimentar perfilAlimentar;

    // --- RELACIONAMENTO N:N COM ENDEREÇOS ---
    @ManyToMany
    @JoinTable(
            name = "Usuario_Endereco",
            joinColumns = @JoinColumn(name = "fk_Usuario_id_usuario"),
            inverseJoinColumns = @JoinColumn(name = "fk_Endereco_id_endereco")
    )
    private List<Endereco> enderecos = new ArrayList<>();

    // --- RELACIONAMENTO N:N COM RESTRIÇÕES ALIMENTARES ---
    @ManyToMany
    @JoinTable(
            name = "Usuario_Restricao_Alimentar",
            joinColumns = @JoinColumn(name = "fk_Usuario_id_usuario"),
            inverseJoinColumns = @JoinColumn(name = "fk_Restricao_Alimentar_id_restricao_alimentar")
    )
    private List<RestricaoAlimentar> restricoesAlimentares = new ArrayList<>();

    public enum ProvedorLogin {
        Local, Google, Facebook
    }
}