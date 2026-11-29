package br.com.oullin.oullin_delivery.service;

import br.com.oullin.oullin_delivery.DTO.request.ItemPedidoRequestDTO;
import br.com.oullin.oullin_delivery.DTO.request.PedidoRequestDTO;
import br.com.oullin.oullin_delivery.DTO.response.PaginaResponseDTO;
import br.com.oullin.oullin_delivery.DTO.response.PedidoResponseDTO;
import br.com.oullin.oullin_delivery.exception.AcessoNegadoException;
import br.com.oullin.oullin_delivery.exception.RecursoNaoEncontradoException;
import br.com.oullin.oullin_delivery.exception.RegraNegocioException;
import br.com.oullin.oullin_delivery.mapper.ResponseMapper;
import br.com.oullin.oullin_delivery.model.Endereco;
import br.com.oullin.oullin_delivery.model.Entregador;
import br.com.oullin.oullin_delivery.model.Notificacao;
import br.com.oullin.oullin_delivery.model.Pagamento;
import br.com.oullin.oullin_delivery.model.Pedido;
import br.com.oullin.oullin_delivery.model.PedidoPratos;
import br.com.oullin.oullin_delivery.model.Pratos;
import br.com.oullin.oullin_delivery.model.Restaurantes;
import br.com.oullin.oullin_delivery.model.Usuario;
import br.com.oullin.oullin_delivery.repository.EnderecoRepository;
import br.com.oullin.oullin_delivery.repository.EntregadorRepository;
import br.com.oullin.oullin_delivery.repository.PagamentoRepository;
import br.com.oullin.oullin_delivery.repository.PedidoPratosRepository;
import br.com.oullin.oullin_delivery.repository.PedidoRepository;
import br.com.oullin.oullin_delivery.repository.PratosRepository;
import br.com.oullin.oullin_delivery.repository.RestauranteRepository;
import br.com.oullin.oullin_delivery.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class PedidoService {

    private static final Map<Pedido.StatusPedido, Set<Pedido.StatusPedido>> TRANSICOES = Map.of(
            Pedido.StatusPedido.CRIADO, Set.of(Pedido.StatusPedido.PAGAMENTO_APROVADO, Pedido.StatusPedido.CANCELADO),
            Pedido.StatusPedido.PAGAMENTO_APROVADO, Set.of(Pedido.StatusPedido.PREPARANDO, Pedido.StatusPedido.CANCELADO),
            Pedido.StatusPedido.PREPARANDO, Set.of(Pedido.StatusPedido.EM_ROTA, Pedido.StatusPedido.CANCELADO),
            Pedido.StatusPedido.EM_ROTA, Set.of(Pedido.StatusPedido.ENTREGUE),
            Pedido.StatusPedido.ENTREGUE, Set.of(),
            Pedido.StatusPedido.CANCELADO, Set.of()
    );

    private final PedidoRepository pedidoRepository;
    private final PedidoPratosRepository pedidoPratosRepository;
    private final PratosRepository pratosRepository;
    private final RestauranteRepository restauranteRepository;
    private final UsuarioRepository usuarioRepository;
    private final EnderecoRepository enderecoRepository;
    private final PagamentoRepository pagamentoRepository;
    private final EntregadorRepository entregadorRepository;
    private final NotificacaoService notificacaoService;

    private final boolean aprovarPagamentoAutomaticamente;

    public PedidoService(PedidoRepository pedidoRepository,
                         PedidoPratosRepository pedidoPratosRepository,
                         PratosRepository pratosRepository,
                         RestauranteRepository restauranteRepository,
                         UsuarioRepository usuarioRepository,
                         EnderecoRepository enderecoRepository,
                         PagamentoRepository pagamentoRepository,
                         EntregadorRepository entregadorRepository,
                         NotificacaoService notificacaoService,
                         @Value("${app.pagamento.aprovar-automaticamente:true}") boolean aprovarPagamentoAutomaticamente) {
        this.pedidoRepository = pedidoRepository;
        this.pedidoPratosRepository = pedidoPratosRepository;
        this.pratosRepository = pratosRepository;
        this.restauranteRepository = restauranteRepository;
        this.usuarioRepository = usuarioRepository;
        this.enderecoRepository = enderecoRepository;
        this.pagamentoRepository = pagamentoRepository;
        this.entregadorRepository = entregadorRepository;
        this.notificacaoService = notificacaoService;
        this.aprovarPagamentoAutomaticamente = aprovarPagamentoAutomaticamente;
    }

    @Transactional
    public PedidoResponseDTO criar(Long idUsuario, PedidoRequestDTO dto) {
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado: " + idUsuario));

        Restaurantes restaurante = restauranteRepository.findById(dto.getIdRestaurante())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Restaurante não encontrado: " + dto.getIdRestaurante()));

        if (!restaurante.isAtivo()) {
            throw new RegraNegocioException("O restaurante está desativado");
        }

        if (restaurante.getStatus() != Restaurantes.StatusOperacionais.ABERTO) {
            throw new RegraNegocioException("O restaurante não está aberto para pedidos");
        }

        Endereco enderecoEntrega = resolverEnderecoEntrega(usuario, dto.getIdEndereco());

        Map<Long, Integer> quantidades = new LinkedHashMap<>();
        BigDecimal subTotal = BigDecimal.ZERO;

        if (dto.getItens() == null || dto.getItens().isEmpty()) {
            throw new RegraNegocioException("Informe pelo menos um item no pedido");
        }

        for (ItemPedidoRequestDTO item : dto.getItens()) {
            if (item.getIdPrato() == null || item.getQuantidade() == null || item.getQuantidade() < 1) {
                throw new RegraNegocioException("Cada item precisa de um prato válido e quantidade maior que zero");
            }

            Pratos prato = pratosRepository.findById(item.getIdPrato())
                    .orElseThrow(() -> new RecursoNaoEncontradoException(
                            "Prato não encontrado: " + item.getIdPrato()));

            if (prato.getRestaurante() == null
                    || !prato.getRestaurante().getIdRestaurante().equals(restaurante.getIdRestaurante())) {
                throw new RegraNegocioException(
                        "O prato " + prato.getNome() + " não pertence ao restaurante informado");
            }

            quantidades.merge(prato.getIdPrato(), item.getQuantidade(), Integer::sum);
            subTotal = subTotal.add(prato.getPreco().multiply(BigDecimal.valueOf(item.getQuantidade())));
        }

        if (restaurante.getPedidoMinimo() != null
                && subTotal.compareTo(restaurante.getPedidoMinimo()) < 0) {
            throw new RegraNegocioException(
                    "O pedido mínimo deste restaurante é R$ " + restaurante.getPedidoMinimo());
        }

        BigDecimal taxaEntrega = restaurante.getTaxaEntrega() == null
                ? BigDecimal.ZERO
                : restaurante.getTaxaEntrega();
        BigDecimal desconto = BigDecimal.ZERO;
        BigDecimal valorTotal = subTotal.add(taxaEntrega).subtract(desconto);

        LocalDateTime agora = LocalDateTime.now();
        int tempoEntrega = restaurante.getTempoEntregaMinuto() == null
                ? 40
                : restaurante.getTempoEntregaMinuto();

        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setRestaurante(restaurante);
        pedido.setEnderecoEntrega(enderecoEntrega);
        pedido.setStatus(Pedido.StatusPedido.CRIADO);
        pedido.setSubTotal(subTotal);
        pedido.setValorEntrega(taxaEntrega);
        pedido.setValorDesconto(desconto);
        pedido.setValorTotal(valorTotal);
        pedido.setCriadoEm(agora);
        pedido.setPrevisaoEntrega(agora.plusMinutes(tempoEntrega));
        pedido.setObservacao(dto.getObservacao());

        Pedido pedidoSalvo = pedidoRepository.saveAndFlush(pedido);

        for (Map.Entry<Long, Integer> entrada : quantidades.entrySet()) {
            Pratos prato = pratosRepository.findById(entrada.getKey())
                    .orElseThrow(() -> new RecursoNaoEncontradoException(
                            "Prato não encontrado: " + entrada.getKey()));

            PedidoPratos itemPedido = new PedidoPratos();
            itemPedido.setIdPedido(pedidoSalvo.getIdPedido());
            itemPedido.setIdPrato(prato.getIdPrato());
            itemPedido.setPedido(pedidoSalvo);
            itemPedido.setPrato(prato);
            itemPedido.setQuantidade(entrada.getValue());
            itemPedido.setPrecoUnitario(prato.getPreco());
            pedidoPratosRepository.save(itemPedido);
        }

        Pagamento pagamento = criarPagamento(pedidoSalvo, usuario, valorTotal, dto.getMetodoPagamento(), agora);

        if (aprovarPagamentoAutomaticamente) {
            pagamento.setStatus(Pagamento.StatusPagamento.APROVADO);
            pagamento.setCodigoAutorizacao("AUTO-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT));
            pagamento.setMensagemRetorno("Pagamento aprovado automaticamente (ambiente de demonstração)");
            pedidoSalvo.setStatus(Pedido.StatusPedido.PAGAMENTO_APROVADO);
            pedidoSalvo.setPagamentoEm(agora);
            pedidoRepository.save(pedidoSalvo);
        }

        pagamentoRepository.save(pagamento);

        notificacaoService.criar(usuario, pedidoSalvo, null,
                "Seu pedido #" + pedidoSalvo.getIdPedido() + " foi recebido e está sendo processado.",
                Notificacao.StatusNotificacao.ABERTO);

        notificacaoService.criar(null, pedidoSalvo, restaurante,
                "Novo pedido #" + pedidoSalvo.getIdPedido() + " recebido.",
                Notificacao.StatusNotificacao.ABERTO);

        return montarResponse(pedidoSalvo);
    }

    @Transactional(readOnly = true)
    public PedidoResponseDTO buscarPorId(Long idPedido, Long idUsuario) {
        Pedido pedido = buscarEntidade(idPedido);

        if (!pedido.getUsuario().getIdUsuario().equals(idUsuario)) {
            throw new AcessoNegadoException("Você só pode acessar os seus próprios pedidos");
        }

        return montarResponse(pedido);
    }

    @Transactional(readOnly = true)
    public PaginaResponseDTO<PedidoResponseDTO> listarDoUsuario(Long idUsuario, Pageable pageable) {
        Page<Pedido> pagina = pedidoRepository.findByUsuario_IdUsuarioOrderByCriadoEmDesc(idUsuario, pageable);
        return PaginaResponseDTO.de(pagina, this::montarResponse);
    }

    @Transactional(readOnly = true)
    public List<PedidoResponseDTO> listarDoRestaurante(Long idRestaurante, String status) {
        List<Pedido> pedidos;

        if (status == null || status.isBlank()) {
            pedidos = pedidoRepository.findByRestaurante_IdRestaurante(idRestaurante);
        } else {
            pedidos = pedidoRepository.findByRestaurante_IdRestauranteAndStatus(
                    idRestaurante, resolverStatus(status));
        }

        return pedidos.stream().map(this::montarResponse).toList();
    }

    @Transactional
    public PedidoResponseDTO atualizarStatus(Long idPedido, String status) {
        Pedido pedido = buscarEntidade(idPedido);
        Pedido.StatusPedido novoStatus = resolverStatus(status);

        if (pedido.getStatus() == novoStatus) {
            return montarResponse(pedido);
        }

        Set<Pedido.StatusPedido> permitidos = TRANSICOES.getOrDefault(pedido.getStatus(), Set.of());
        if (!permitidos.contains(novoStatus)) {
            throw new RegraNegocioException(
                    "Não é possível alterar o pedido de " + pedido.getStatus() + " para " + novoStatus);
        }

        LocalDateTime agora = LocalDateTime.now();
        pedido.setStatus(novoStatus);

        switch (novoStatus) {
            case PAGAMENTO_APROVADO -> {
                pedido.setPagamentoEm(agora);
                aprovarPagamento(pedido);
            }
            case EM_ROTA -> pedido.setDespachoEm(agora);
            case ENTREGUE -> pedido.setEntregaEm(agora);
            case CANCELADO -> estornarPagamento(pedido);
            default -> {
            }
        }

        Pedido salvo = pedidoRepository.save(pedido);

        notificacaoService.criar(pedido.getUsuario(), salvo, null,
                "Pedido #" + salvo.getIdPedido() + " atualizado para " + novoStatus.name() + ".",
                Notificacao.StatusNotificacao.ABERTO);

        return montarResponse(salvo);
    }

    @Transactional
    public PedidoResponseDTO cancelar(Long idPedido, Long idUsuario) {
        Pedido pedido = buscarEntidade(idPedido);

        if (!pedido.getUsuario().getIdUsuario().equals(idUsuario)) {
            throw new AcessoNegadoException("Você só pode cancelar os seus próprios pedidos");
        }

        if (pedido.getStatus() == Pedido.StatusPedido.ENTREGUE) {
            throw new RegraNegocioException("Pedidos já entregues não podem ser cancelados");
        }

        if (pedido.getStatus() == Pedido.StatusPedido.CANCELADO) {
            return montarResponse(pedido);
        }

        return atualizarStatus(idPedido, Pedido.StatusPedido.CANCELADO.name());
    }

    @Transactional
    public PedidoResponseDTO atribuirEntregador(Long idPedido, Long idEntregador) {
        Pedido pedido = buscarEntidade(idPedido);

        Entregador entregador = entregadorRepository.findById(idEntregador)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Entregador não encontrado: " + idEntregador));

        if (!entregador.isAtivo()) {
            throw new RegraNegocioException("O entregador está inativo");
        }

        pedido.setEntregador(entregador);
        Pedido salvo = pedidoRepository.save(pedido);

        notificacaoService.criar(pedido.getUsuario(), salvo, null,
                "O entregador " + entregador.getNome() + " foi atribuído ao pedido #" + salvo.getIdPedido() + ".",
                Notificacao.StatusNotificacao.ABERTO);

        return montarResponse(salvo);
    }

    @Transactional(readOnly = true)
    public Pedido buscarEntidade(Long idPedido) {
        return pedidoRepository.findById(idPedido)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido não encontrado: " + idPedido));
    }

    private Endereco resolverEnderecoEntrega(Usuario usuario, Long idEndereco) {
        if (idEndereco == null) {
            return null;
        }

        Endereco endereco = enderecoRepository.findById(idEndereco)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Endereço não encontrado: " + idEndereco));

        boolean pertenceAoUsuario = usuario.getEnderecos().stream()
                .anyMatch(e -> e.getIdEndereco() != null && e.getIdEndereco().equals(idEndereco));

        if (!pertenceAoUsuario) {
            throw new RegraNegocioException("O endereço informado não pertence ao usuário");
        }

        return endereco;
    }

    private Pagamento criarPagamento(Pedido pedido,
                                     Usuario usuario,
                                     BigDecimal valor,
                                     String metodo,
                                     LocalDateTime agora) {
        Pagamento pagamento = new Pagamento();
        pagamento.setPedido(pedido);
        pagamento.setUsuario(usuario);
        pagamento.setValorPago(valor);
        pagamento.setMetodo(resolverMetodo(metodo));
        pagamento.setStatus(Pagamento.StatusPagamento.PROCESSANDO);
        pagamento.setTransacaoGatewayId(UUID.randomUUID().toString());
        pagamento.setMensagemRetorno("Pagamento criado em " + agora);
        return pagamento;
    }

    private void aprovarPagamento(Pedido pedido) {
        pagamentoRepository.findFirstByPedido_IdPedidoOrderByIdPagamentoDesc(pedido.getIdPedido())
                .ifPresent(pagamento -> {
                    pagamento.setStatus(Pagamento.StatusPagamento.APROVADO);
                    pagamento.setMensagemRetorno("Pagamento aprovado");
                    pagamentoRepository.save(pagamento);
                });
    }

    private void estornarPagamento(Pedido pedido) {
        pagamentoRepository.findFirstByPedido_IdPedidoOrderByIdPagamentoDesc(pedido.getIdPedido())
                .ifPresent(pagamento -> {
                    pagamento.setStatus(Pagamento.StatusPagamento.ESTORNADO);
                    pagamento.setMensagemRetorno("Pagamento estornado pelo cancelamento do pedido");
                    pagamentoRepository.save(pagamento);
                });
    }

    private PedidoResponseDTO montarResponse(Pedido pedido) {
        List<PedidoPratos> itens = pedidoPratosRepository.findByIdPedido(pedido.getIdPedido());
        Pagamento pagamento = pagamentoRepository
                .findFirstByPedido_IdPedidoOrderByIdPagamentoDesc(pedido.getIdPedido())
                .orElse(null);

        return ResponseMapper.pedido(pedido, itens, pagamento);
    }

    private Pedido.StatusPedido resolverStatus(String status) {
        if (status == null || status.isBlank()) {
            throw new RegraNegocioException("O status é obrigatório");
        }

        try {
            return Pedido.StatusPedido.valueOf(status.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new RegraNegocioException("Status de pedido inválido: " + status);
        }
    }

    private Pagamento.MetodoPagamento resolverMetodo(String metodo) {
        if (metodo == null || metodo.isBlank()) {
            return Pagamento.MetodoPagamento.PIX;
        }

        try {
            return Pagamento.MetodoPagamento.valueOf(metodo.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new RegraNegocioException("Método de pagamento inválido: " + metodo);
        }
    }
}
