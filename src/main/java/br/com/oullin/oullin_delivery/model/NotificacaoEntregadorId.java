package br.com.oullin.oullin_delivery.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class NotificacaoEntregadorId implements Serializable {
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