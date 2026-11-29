package br.com.oullin.oullin_delivery.controller;

import br.com.oullin.oullin_delivery.DTO.request.AtualizarStatusPagamentoDTO;
import br.com.oullin.oullin_delivery.DTO.response.PagamentoResponseDTO;
import br.com.oullin.oullin_delivery.security.UsuarioAtual;
import br.com.oullin.oullin_delivery.service.PagamentoService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PagamentoController {

    private final PagamentoService pagamentoService;

    public PagamentoController(PagamentoService pagamentoService) {
        this.pagamentoService = pagamentoService;
    }

    @GetMapping("/pedidos/{idPedido}/pagamento")
    public PagamentoResponseDTO buscarPorPedido(@PathVariable Long idPedido, Authentication authentication) {
        return pagamentoService.buscarPorPedido(idPedido, UsuarioAtual.id(authentication));
    }

    @GetMapping("/pagamentos/{idPagamento}")
    public PagamentoResponseDTO buscar(@PathVariable Long idPagamento, Authentication authentication) {
        return pagamentoService.buscarPorId(idPagamento, UsuarioAtual.id(authentication));
    }

    @PatchMapping("/pagamentos/{idPagamento}/status")
    public PagamentoResponseDTO alterarStatus(@PathVariable Long idPagamento,
                                              @Valid @RequestBody AtualizarStatusPagamentoDTO dto,
                                              Authentication authentication) {
        return pagamentoService.alterarStatus(idPagamento, dto.getStatus(), UsuarioAtual.id(authentication));
    }
}
