package br.com.oullin.oullin_delivery.repository;

import br.com.oullin.oullin_delivery.model.Pagamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

enum MetodoPagamento {
    PIX, CARTAO_CREDITO, CARTAO_DEBITO, CARTEIRA_DIGITAL, VOUCHER
}

enum StatusPagamento {
    PROCESSANDO, APROVADO, RECUSADO, ESTORNADO, CHARGEBACK
}

@Repository
public interface PagamentoRepository extends JpaRepository<Pagamento, Long> {

    List<Pagamento> findByUsuario_IdUsuario(Long idUsuario);

    List<Pagamento> findByStatusPagamento(StatusPagamento statusPagamento);

    Optional<Pagamento> findByTransacaoGatewayId(String transacaoGatewayId);

    List<Pagamento> findByUsuario_IdUsuarioAndMetodoPagamento(Long idUsuario, MetodoPagamento metodoPagamento);

    @Query("SELECT SUM(p.valorPago) FROM Pagamento p WHERE p.usuario.idUsuario = :idUsuario AND p.statusPagamento = 'APROVADO'")
    BigDecimal somarValorGastoAprovadoPorUsuario(@Param("idUsuario") Long idUsuario);
}