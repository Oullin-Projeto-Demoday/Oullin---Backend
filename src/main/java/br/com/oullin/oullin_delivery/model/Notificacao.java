package br.com.oullin.oullin_delivery.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "Notificacao")
public class Notificacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_notificacao")
    private Long idNotificacao;

    @Column(name = "horario_envio")
    private LocalDateTime horarioEnvio;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_notificacao", nullable = false)
    private StatusNotificacao statusNotificacao;

    @Column(name = "lido")
    private Boolean lido;

    @Column(length = 255)
    private String mensagem;

    // Relação N:1 com o Restaurante
    @ManyToOne
    @JoinColumn(name = "fk_Restaurantes_id_restaurante")
    private Restaurantes restaurante;

    // Relação N:1 com o Usuário que recebe a notificação
    @ManyToOne
    @JoinColumn(name = "fk_Usuario_id_usuario")
    private Usuario usuario;

    // Relação N:1 com o Pedido relacionado
    @ManyToOne
    @JoinColumn(name = "fk_Pedido_id_pedido")
    private Pedido pedido;

    public enum StatusNotificacao {
        ABERTO,
        CANCELADO,
        ACEITO
    }
}