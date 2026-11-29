package br.com.oullin.oullin_delivery.service;

import br.com.oullin.oullin_delivery.DTO.request.ComentarioRequestDTO;
import br.com.oullin.oullin_delivery.DTO.response.ComentarioResponseDTO;
import br.com.oullin.oullin_delivery.exception.AcessoNegadoException;
import br.com.oullin.oullin_delivery.exception.RecursoNaoEncontradoException;
import br.com.oullin.oullin_delivery.exception.RegraNegocioException;
import br.com.oullin.oullin_delivery.mapper.ResponseMapper;
import br.com.oullin.oullin_delivery.model.Comentario;
import br.com.oullin.oullin_delivery.model.Pedido;
import br.com.oullin.oullin_delivery.model.Restaurantes;
import br.com.oullin.oullin_delivery.repository.ComentarioRepository;
import br.com.oullin.oullin_delivery.repository.PedidoRepository;
import br.com.oullin.oullin_delivery.repository.RestauranteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ComentarioService {

    private final ComentarioRepository comentarioRepository;
    private final PedidoRepository pedidoRepository;
    private final RestauranteRepository restauranteRepository;

    public ComentarioService(ComentarioRepository comentarioRepository,
                             PedidoRepository pedidoRepository,
                             RestauranteRepository restauranteRepository) {
        this.comentarioRepository = comentarioRepository;
        this.pedidoRepository = pedidoRepository;
        this.restauranteRepository = restauranteRepository;
    }

    @Transactional
    public ComentarioResponseDTO avaliar(Long idPedido, Long idUsuario, ComentarioRequestDTO dto) {
        Pedido pedido = pedidoRepository.findById(idPedido)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido não encontrado: " + idPedido));

        if (!pedido.getUsuario().getIdUsuario().equals(idUsuario)) {
            throw new AcessoNegadoException("Você só pode avaliar os seus próprios pedidos");
        }

        if (pedido.getStatus() != Pedido.StatusPedido.ENTREGUE) {
            throw new RegraNegocioException("Só é possível avaliar pedidos já entregues");
        }

        if (comentarioRepository.existsByPedido_IdPedido(idPedido)) {
            throw new RegraNegocioException("Este pedido já foi avaliado");
        }

        Comentario comentario = new Comentario();
        comentario.setPedido(pedido);
        comentario.setUsuario(pedido.getUsuario());
        comentario.setRestaurante(pedido.getRestaurante());
        comentario.setNota(dto.getNota());
        comentario.setComentario(dto.getComentario());
        comentario.setDataEnvio(LocalDateTime.now());
        comentario.setCurtida(0);
        comentario.setDesaprovado(0);

        Comentario salvo = comentarioRepository.save(comentario);
        atualizarMediaRestaurante(pedido.getRestaurante());

        return ResponseMapper.comentario(salvo);
    }

    @Transactional(readOnly = true)
    public List<ComentarioResponseDTO> listarDoRestaurante(Long idRestaurante) {
        return comentarioRepository.findByRestaurante_IdRestauranteOrderByDataEnvioDesc(idRestaurante)
                .stream()
                .map(ResponseMapper::comentario)
                .toList();
    }

    private void atualizarMediaRestaurante(Restaurantes restaurante) {
        Double media = comentarioRepository.mediaNotasPorRestaurante(restaurante.getIdRestaurante());
        long total = comentarioRepository.countByRestaurante_IdRestaurante(restaurante.getIdRestaurante());

        restaurante.setAvaliacaoMedia(media == null
                ? null
                : BigDecimal.valueOf(media).setScale(2, RoundingMode.HALF_UP));
        restaurante.setTotalAvaliacoes((int) total);

        restauranteRepository.save(restaurante);
    }
}
