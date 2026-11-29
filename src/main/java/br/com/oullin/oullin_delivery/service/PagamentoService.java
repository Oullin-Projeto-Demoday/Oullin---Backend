package br.com.oullin.oullin_delivery.service;

import br.com.oullin.oullin_delivery.DTO.response.PagamentoResponseDTO;
import br.com.oullin.oullin_delivery.exception.AcessoNegadoException;
import br.com.oullin.oullin_delivery.exception.RecursoNaoEncontradoException;
import br.com.oullin.oullin_delivery.exception.RegraNegocioException;
import br.com.oullin.oullin_delivery.mapper.ResponseMapper;
import br.com.oullin.oullin_delivery.model.Pagamento;
import br.com.oullin.oullin_delivery.model.Pedido;
import br.com.oullin.oullin_delivery.repository.PagamentoRepository;
import br.com.oullin.oullin_delivery.repository.PedidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Locale;

@Service
public class PagamentoService {

    private final PagamentoRepository pagamentoRepository;
    private final PedidoRepository pedidoRepository;

    public PagamentoService(PagamentoRepository pagamentoRepository, PedidoRepository pedidoRepository) {
        this.pagamentoRepository = pagamentoRepository;
        this.pedidoRepository = pedidoRepository;
    }

    @Transactional(readOnly = true)
    public PagamentoResponseDTO buscarPorId(Long idPagamento, Long idUsuario) {
        Pagamento pagamento = buscarEntidade(idPagamento);
        validarDono(pagamento, idUsuario);
        return ResponseMapper.pagamento(pagamento);
    }

    @Transactional(readOnly = true)
    public PagamentoResponseDTO buscarPorPedido(Long idPedido, Long idUsuario) {
        Pagamento pagamento = pagamentoRepository
                .findFirstByPedido_IdPedidoOrderByIdPagamentoDesc(idPedido)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Nenhum pagamento encontrado para o pedido: " + idPedido));

        validarDono(pagamento, idUsuario);
        return ResponseMapper.pagamento(pagamento);
    }

    @Transactional
    public PagamentoResponseDTO alterarStatus(Long idPagamento, String status, Long idUsuario) {
        Pagamento pagamento = buscarEntidade(idPagamento);
        validarDono(pagamento, idUsuario);

        Pagamento.StatusPagamento novoStatus = resolverStatus(status);
        pagamento.setStatus(novoStatus);

        Pedido pedido = pagamento.getPedido();

        if (novoStatus == Pagamento.StatusPagamento.APROVADO && pedido != null) {
            if (pedido.getStatus() == Pedido.StatusPedido.CRIADO) {
                pedido.setStatus(Pedido.StatusPedido.PAGAMENTO_APROVADO);
                pedido.setPagamentoEm(LocalDateTime.now());
            }
            pagamento.setMensagemRetorno("Pagamento aprovado");
        }

        if (novoStatus == Pagamento.StatusPagamento.RECUSADO) {
            pagamento.setMensagemRetorno("Pagamento recusado");
            if (pedido != null && pedido.getStatus() == Pedido.StatusPedido.CRIADO) {
                pedido.setStatus(Pedido.StatusPedido.CANCELADO);
            }
        }

        if (novoStatus == Pagamento.StatusPagamento.ESTORNADO) {
            pagamento.setMensagemRetorno("Pagamento estornado");
            if (pedido != null
                    && pedido.getStatus() != Pedido.StatusPedido.ENTREGUE
                    && pedido.getStatus() != Pedido.StatusPedido.CANCELADO) {
                pedido.setStatus(Pedido.StatusPedido.CANCELADO);
            }
        }

        if (pedido != null) {
            pedidoRepository.save(pedido);
        }

        return ResponseMapper.pagamento(pagamentoRepository.save(pagamento));
    }

    private Pagamento buscarEntidade(Long idPagamento) {
        return pagamentoRepository.findById(idPagamento)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Pagamento não encontrado: " + idPagamento));
    }

    private void validarDono(Pagamento pagamento, Long idUsuario) {
        if (pagamento.getUsuario() == null
                || !pagamento.getUsuario().getIdUsuario().equals(idUsuario)) {
            throw new AcessoNegadoException("Você só pode acessar os seus próprios pagamentos");
        }
    }

    private Pagamento.StatusPagamento resolverStatus(String status) {
        if (status == null || status.isBlank()) {
            throw new RegraNegocioException("O status do pagamento é obrigatório");
        }

        try {
            return Pagamento.StatusPagamento.valueOf(status.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new RegraNegocioException("Status de pagamento inválido: " + status);
        }
    }
}
