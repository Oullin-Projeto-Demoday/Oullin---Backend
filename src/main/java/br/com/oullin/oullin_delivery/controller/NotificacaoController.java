package br.com.oullin.oullin_delivery.controller;

import br.com.oullin.oullin_delivery.DTO.response.NotificacaoResponseDTO;
import br.com.oullin.oullin_delivery.security.UsuarioAtual;
import br.com.oullin.oullin_delivery.service.NotificacaoService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class NotificacaoController {

    private final NotificacaoService notificacaoService;

    public NotificacaoController(NotificacaoService notificacaoService) {
        this.notificacaoService = notificacaoService;
    }

    @GetMapping("/usuarios/{idUsuario}/notificacoes")
    public List<NotificacaoResponseDTO> listar(@PathVariable Long idUsuario, Authentication authentication) {
        UsuarioAtual.validarAcesso(idUsuario, authentication);
        return notificacaoService.listarDoUsuario(idUsuario);
    }

    @GetMapping("/usuarios/{idUsuario}/notificacoes/nao-lidas")
    public Map<String, Long> contarNaoLidas(@PathVariable Long idUsuario, Authentication authentication) {
        UsuarioAtual.validarAcesso(idUsuario, authentication);
        return Map.of("quantidade", notificacaoService.contarNaoLidas(idUsuario));
    }

    @PatchMapping("/notificacoes/{idNotificacao}/lida")
    public NotificacaoResponseDTO marcarLida(@PathVariable Long idNotificacao, Authentication authentication) {
        return notificacaoService.marcarLida(idNotificacao, UsuarioAtual.id(authentication));
    }
}
