package br.com.oullin.oullin_delivery.repository;

import br.com.oullin.oullin_delivery.model.Pagamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

// ==========================================
// 1. ENUMS DA TABELA PAGAMENTO
// ==========================================

enum MetodoPagamento {
    PIX, CARTAO_CREDITO, CARTAO_DEBITO, CARTEIRA_DIGITAL, VOUCHER
}

enum StatusPagamento {
    PROCESSANDO, APROVADO, RECUSADO, ESTORNADO, CHARGEBACK
}

// ==========================================
// 2. REPOSITORY E QUERIES
// ==========================================

@Repository
public interface PagamentoRepository extends JpaRepository<Pagamento, Long> {

    // 1. Buscar pagamentos pelo ID do usuário dono da conta
    List<Pagamento> findByUsuario_IdUsuario(Long idUsuario);

    // 2. Buscar pagamentos filtrados por status (ex: ver todos os 'PROCESSANDO' ou 'APROVADO')
    List<Pagamento> findByStatusPagamento(StatusPagamento statusPagamento);

    // 3. Buscar pagamento pelo ID da transação no Gateway (Útil para webhooks de confirmação de pagamento)
    Optional<Pagamento> findByTransacaoGatewayId(String transacaoGatewayId);

    // 4. Buscar pagamentos de um usuário filtrados por um método específico (ex: ver todos os pagamentos via PIX do usuário)
    List<Pagamento> findByUsuario_IdUsuarioAndMetodoPagamento(Long idUsuario, MetodoPagamento metodoPagamento);

    // 5. Consulta customizada com JPQL para somar quanto um usuário já gastou em pagamentos aprovados
    @Query("SELECT SUM(p.valorPago) FROM Pagamento p WHERE p.usuario.idUsuario = :idUsuario AND p.statusPagamento = 'APROVADO'")
    BigDecimal somarValorGastoAprovadoPorUsuario(@Param("idUsuario") Long idUsuario);
}