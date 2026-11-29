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
@Table(name = "Notificacao_Entregador")
@IdClass(NotificacaoEntregadorId.class)
public class NotificacaoEntregador {

    @Id
    @Column(name = "fk_Entregador_id_entregador")
    private Long idEntregador;

    @Id
    @Column(name = "fk_Notificacao_id_notificacao")
    private Long idNotificacao;

    @ManyToOne
    @JoinColumn(name = "fk_Entregador_id_entregador", referencedColumnName = "id_entregador", insertable = false, updatable = false)
    private Entregador entregador;

    @ManyToOne
    @JoinColumn(name = "fk_Notificacao_id_notificacao", referencedColumnName = "id_notificacao", insertable = false, updatable = false)
    private Notificacao notificacao;

    // Classe auxiliar para a Chave Composta exigida pelo JPA

}