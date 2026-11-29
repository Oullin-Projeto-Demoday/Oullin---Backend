package br.com.oullin.oullin_delivery.service;

import br.com.oullin.oullin_delivery.DTO.response.NotificacaoResponseDTO;
import br.com.oullin.oullin_delivery.exception.AcessoNegadoException;
import br.com.oullin.oullin_delivery.exception.RecursoNaoEncontradoException;
import br.com.oullin.oullin_delivery.mapper.ResponseMapper;
import br.com.oullin.oullin_delivery.model.Notificacao;
import br.com.oullin.oullin_delivery.model.Pedido;
import br.com.oullin.oullin_delivery.model.Restaurantes;
import br.com.oullin.oullin_delivery.model.Usuario;
import br.com.oullin.oullin_delivery.repository.NotificacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificacaoService {

    private final NotificacaoRepository notificacaoRepository;

    public NotificacaoService(NotificacaoRepository notificacaoRepository) {
        this.notificacaoRepository = notificacaoRepository;
    }

    @Transactional
    public NotificacaoResponseDTO criar(Usuario usuario,
                                        Pedido pedido,
                                        Restaurantes restaurante,
                                        String mensagem,
                                        Notificacao.StatusNotificacao status) {
        Notificacao notificacao = new Notificacao();
        notificacao.setUsuario(usuario);
        notificacao.setPedido(pedido);
        notificacao.setRestaurante(restaurante);
        notificacao.setMensagem(mensagem);
        notificacao.setStatusNotificacao(status == null ? Notificacao.StatusNotificacao.ABERTO : status);
        notificacao.setLido(false);
        notificacao.setHorarioEnvio(LocalDateTime.now());

        return ResponseMapper.notificacao(notificacaoRepository.save(notificacao));
    }

    @Transactional(readOnly = true)
    public List<NotificacaoResponseDTO> listarDoUsuario(Long idUsuario) {
        return notificacaoRepository.findByUsuario_IdUsuarioOrderByHorarioEnvioDesc(idUsuario)
                .stream()
                .map(ResponseMapper::notificacao)
                .toList();
    }

    @Transactional(readOnly = true)
    public long contarNaoLidas(Long idUsuario) {
        return notificacaoRepository.countByUsuario_IdUsuarioAndLidoFalse(idUsuario);
    }

    @Transactional
    public NotificacaoResponseDTO marcarLida(Long idNotificacao, Long idUsuario) {
        Notificacao notificacao = notificacaoRepository.findById(idNotificacao)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Notificação não encontrada: " + idNotificacao));

        if (notificacao.getUsuario() == null
                || !notificacao.getUsuario().getIdUsuario().equals(idUsuario)) {
            throw new AcessoNegadoException("Essa notificação não pertence ao usuário informado");
        }

        notificacao.setLido(true);
        return ResponseMapper.notificacao(notificacaoRepository.save(notificacao));
    }
}
