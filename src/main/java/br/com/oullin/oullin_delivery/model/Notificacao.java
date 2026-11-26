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
    private Long idNotificacao;

    @Column(name = "horario_envio")
    private LocalDateTime horarioEnvio;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_notificacao", nullable = false)
    private StatusNotificacao statusNotificacao;

    @Column(name = "lido")
    private Boolean lido;

    // Relação N:1 com o Restaurante
    @ManyToOne
    @JoinColumn(name = "fk_Restaurantes_id_restaurante")
    private Restaurantes restaurante;

    public enum StatusNotificacao {
        ABERTO,
        CANCELADO,
        ACEITO
    }
}