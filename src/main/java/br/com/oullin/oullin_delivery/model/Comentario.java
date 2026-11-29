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
@Table(name = "Comentario")
public class Comentario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_comentario")
    private Long idComentario;

    @Column(name = "comentario", columnDefinition = "TEXT")
    private String comentario;

    @Column(name = "curtida")
    private Integer curtida;

    @Column(name = "desaprovado")
    private Integer desaprovado;

    @Column(name = "data_envio")
    private LocalDateTime dataEnvio;

    @Column(nullable = false)
    private Integer nota;

    @ManyToOne
    @JoinColumn(name = "fk_Usuario_id_usuario")
    private Usuario usuario;

    @ManyToOne
    @JoinColumn(name = "fk_Restaurantes_id_restaurante", nullable = false)
    private Restaurantes restaurante;

    @ManyToOne
    @JoinColumn(name = "fk_Pedido_id_pedido", unique = true)
    private Pedido pedido;

}