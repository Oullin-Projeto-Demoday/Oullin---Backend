package br.com.oullin.oullin_delivery.repository;

import br.com.oullin.oullin_delivery.model.Pagamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface PagamentoRepository extends JpaRepository<Pagamento, Long> {

    List<Pagamento> findByUsuario_IdUsuario(Long idUsuario);

    List<Pagamento> findByStatus(Pagamento.StatusPagamento status);

    Optional<Pagamento> findByTransacaoGatewayId(String transacaoGatewayId);

    List<Pagamento> findByUsuario_IdUsuarioAndMetodo(Long idUsuario, Pagamento.MetodoPagamento metodo);

    Optional<Pagamento> findFirstByPedido_IdPedidoOrderByIdPagamentoDesc(Long idPedido);

    List<Pagamento> findByPedido_IdPedido(Long idPedido);

    @Query("SELECT SUM(p.valorPago) FROM Pagamento p WHERE p.usuario.idUsuario = :idUsuario AND p.status = :status")
    BigDecimal somarValorGastoPorUsuarioEStatus(@Param("idUsuario") Long idUsuario,
                                                @Param("status") Pagamento.StatusPagamento status);

    default BigDecimal somarValorGastoAprovadoPorUsuario(Long idUsuario) {
        return somarValorGastoPorUsuarioEStatus(idUsuario, Pagamento.StatusPagamento.APROVADO);
    }
}
