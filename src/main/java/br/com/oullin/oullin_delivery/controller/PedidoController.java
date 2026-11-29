package br.com.oullin.oullin_delivery.controller;

import br.com.oullin.oullin_delivery.DTO.request.AtribuirEntregadorDTO;
import br.com.oullin.oullin_delivery.DTO.request.AtualizarStatusPedidoDTO;
import br.com.oullin.oullin_delivery.DTO.request.PedidoRequestDTO;
import br.com.oullin.oullin_delivery.DTO.response.PaginaResponseDTO;
import br.com.oullin.oullin_delivery.DTO.response.PedidoResponseDTO;
import br.com.oullin.oullin_delivery.security.UsuarioAtual;
import br.com.oullin.oullin_delivery.service.PedidoService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @PostMapping("/pedidos")
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoResponseDTO criar(@Valid @RequestBody PedidoRequestDTO dto, Authentication authentication) {
        return pedidoService.criar(UsuarioAtual.id(authentication), dto);
    }

    @GetMapping("/pedidos/{idPedido}")
    public PedidoResponseDTO buscar(@PathVariable Long idPedido, Authentication authentication) {
        return pedidoService.buscarPorId(idPedido, UsuarioAtual.id(authentication));
    }

    @GetMapping("/usuarios/{idUsuario}/pedidos")
    public PaginaResponseDTO<PedidoResponseDTO> listarDoUsuario(
            @PathVariable Long idUsuario,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {

        UsuarioAtual.validarAcesso(idUsuario, authentication);

        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), 100),
                Sort.by("criadoEm").descending());

        return pedidoService.listarDoUsuario(idUsuario, pageable);
    }

    @GetMapping("/restaurantes/{idRestaurante}/pedidos")
    public List<PedidoResponseDTO> listarDoRestaurante(
            @PathVariable Long idRestaurante,
            @RequestParam(required = false) String status) {

        return pedidoService.listarDoRestaurante(idRestaurante, status);
    }

    @PatchMapping("/pedidos/{idPedido}/status")
    public PedidoResponseDTO atualizarStatus(@PathVariable Long idPedido,
                                             @Valid @RequestBody AtualizarStatusPedidoDTO dto) {
        return pedidoService.atualizarStatus(idPedido, dto.getStatus());
    }

    @PostMapping("/pedidos/{idPedido}/cancelar")
    public PedidoResponseDTO cancelar(@PathVariable Long idPedido, Authentication authentication) {
        return pedidoService.cancelar(idPedido, UsuarioAtual.id(authentication));
    }

    @PatchMapping("/pedidos/{idPedido}/entregador")
    public PedidoResponseDTO atribuirEntregador(@PathVariable Long idPedido,
                                                @Valid @RequestBody AtribuirEntregadorDTO dto) {
        return pedidoService.atribuirEntregador(idPedido, dto.getIdEntregador());
    }
}
