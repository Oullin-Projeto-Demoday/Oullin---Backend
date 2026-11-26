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
@IdClass(NotificacaoEntregador.NotificacaoEntregadorId.class)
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
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class NotificacaoEntregadorId implements Serializable {
        private Long idEntregador;
        private Long idNotificacao;

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            NotificacaoEntregadorId that = (NotificacaoEntregadorId) o;
            return Objects.equals(idEntregador, that.idEntregador) &&
                    Objects.equals(idNotificacao, that.idNotificacao);
        }

        @Override
        public int hashCode() {
            return Objects.hash(idEntregador, idNotificacao);
        }
    }
}