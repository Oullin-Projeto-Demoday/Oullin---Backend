package br.com.oullin.oullin_delivery.mapper;

import br.com.oullin.oullin_delivery.DTO.response.ComentarioResponseDTO;
import br.com.oullin.oullin_delivery.DTO.response.EnderecoResponseDTO;
import br.com.oullin.oullin_delivery.DTO.response.EntregadorResponseDTO;
import br.com.oullin.oullin_delivery.DTO.response.ItemPedidoResponseDTO;
import br.com.oullin.oullin_delivery.DTO.response.NotificacaoResponseDTO;
import br.com.oullin.oullin_delivery.DTO.response.PagamentoResponseDTO;
import br.com.oullin.oullin_delivery.DTO.response.PedidoResponseDTO;
import br.com.oullin.oullin_delivery.DTO.response.PerfilAlimentarResponseDTO;
import br.com.oullin.oullin_delivery.DTO.response.PratoResponseDTO;
import br.com.oullin.oullin_delivery.DTO.response.PreferenciaAlimentarResponseDTO;
import br.com.oullin.oullin_delivery.DTO.response.RestauranteResumoDTO;
import br.com.oullin.oullin_delivery.DTO.response.RestauranteResponseDTO;
import br.com.oullin.oullin_delivery.DTO.response.RestricaoAlimentarResponseDTO;
import br.com.oullin.oullin_delivery.DTO.response.UsuarioResponseDTO;
import br.com.oullin.oullin_delivery.model.Comentario;
import br.com.oullin.oullin_delivery.model.Endereco;
import br.com.oullin.oullin_delivery.model.Entregador;
import br.com.oullin.oullin_delivery.model.Ingrediente;
import br.com.oullin.oullin_delivery.model.Notificacao;
import br.com.oullin.oullin_delivery.model.Pagamento;
import br.com.oullin.oullin_delivery.model.Pedido;
import br.com.oullin.oullin_delivery.model.PedidoPratos;
import br.com.oullin.oullin_delivery.model.PerfilAlimentar;
import br.com.oullin.oullin_delivery.model.Pratos;
import br.com.oullin.oullin_delivery.model.PreferenciaAlimentar;
import br.com.oullin.oullin_delivery.model.Restaurantes;
import br.com.oullin.oullin_delivery.model.RestricaoAlimentar;
import br.com.oullin.oullin_delivery.model.Usuario;

import java.math.BigDecimal;
import java.util.List;

public final class ResponseMapper {

    private ResponseMapper() {
    }

    private static String fotoUrl(String recurso, Long id, byte[] foto) {
        if (foto == null || foto.length == 0 || id == null) {
            return null;
        }
        return "/" + recurso + "/" + id + "/foto";
    }

    public static UsuarioResponseDTO usuario(Usuario u) {
        return new UsuarioResponseDTO(
                u.getIdUsuario(),
                u.getNome(),
                u.getSobrenome(),
                u.getEmail(),
                u.getCpf(),
                u.getTelefone(),
                u.getDataNascimento(),
                u.isAtivo(),
                u.getProvedorLogin() == null ? null : u.getProvedorLogin().name(),
                fotoUrl("usuarios", u.getIdUsuario(), u.getFoto()),
                u.getDataCadastroUsuario()
        );
    }

    public static EnderecoResponseDTO endereco(Endereco e) {
        if (e == null) {
            return null;
        }
        return new EnderecoResponseDTO(
                e.getIdEndereco(),
                e.getCep(),
                e.getLogradouro(),
                e.getNumero(),
                e.getBairro(),
                e.getCidade(),
                e.getEstado(),
                e.getComplementos(),
                e.getApelido(),
                e.getLatitude(),
                e.getLongitude()
        );
    }

    public static RestricaoAlimentarResponseDTO restricao(RestricaoAlimentar r) {
        return new RestricaoAlimentarResponseDTO(
                r.getIdRestricao(),
                r.getNome(),
                r.getNivelSensibilidade() == null ? null : r.getNivelSensibilidade().name(),
                r.getContaminacaoCruzada(),
                r.getDescricao()
        );
    }

    public static PreferenciaAlimentarResponseDTO preferencia(PreferenciaAlimentar p) {
        return new PreferenciaAlimentarResponseDTO(p.getIdPreferenciaAlimentar(), p.getNome());
    }

    public static PerfilAlimentarResponseDTO perfil(PerfilAlimentar p) {
        if (p == null) {
            return null;
        }

        List<PreferenciaAlimentarResponseDTO> preferencias = p.getPreferenciasAlimentares() == null
                ? List.of()
                : p.getPreferenciasAlimentares().stream().map(ResponseMapper::preferencia).toList();

        return new PerfilAlimentarResponseDTO(
                p.getIdPerfilAlimentar(),
                p.getProcuraDia(),
                preferencias,
                p.getUsuario() == null ? null : p.getUsuario().getIdUsuario()
        );
    }

    public static RestauranteResumoDTO restauranteResumo(Restaurantes r) {
        return new RestauranteResumoDTO(
                r.getIdRestaurante(),
                r.getNomeFantasia(),
                r.getMarca(),
                r.getStatus() == null ? null : r.getStatus().name(),
                r.isAtivo(),
                fotoUrl("restaurantes", r.getIdRestaurante(), r.getFoto()),
                r.getAvaliacaoMedia(),
                r.getTotalAvaliacoes(),
                r.getTaxaEntrega(),
                r.getTempoEntregaMinuto(),
                r.getPedidoMinimo(),
                r.getEndereco() == null ? null : r.getEndereco().getBairro(),
                r.getEndereco() == null ? null : r.getEndereco().getCidade()
        );
    }

    public static RestauranteResponseDTO restaurante(Restaurantes r) {
        return new RestauranteResponseDTO(
                r.getIdRestaurante(),
                r.getCnpj(),
                r.getNomeFantasia(),
                r.getRazaoSocial(),
                r.getMarca(),
                r.getStatus() == null ? null : r.getStatus().name(),
                r.isAtivo(),
                r.getAceiteTermos(),
                r.getVersaoTermos(),
                r.getTaxaComissaoPlataforma(),
                r.getTaxaEntrega(),
                r.getTempoEntregaMinuto(),
                r.getPedidoMinimo(),
                r.getAvaliacaoMedia(),
                r.getTotalAvaliacoes(),
                fotoUrl("restaurantes", r.getIdRestaurante(), r.getFoto()),
                r.getDataCadastroRestaurante(),
                endereco(r.getEndereco())
        );
    }

    public static PratoResponseDTO prato(Pratos p) {
        List<String> ingredientes = p.getIngredientes() == null
                ? List.of()
                : p.getIngredientes().stream().map(Ingrediente::getNome).toList();

        List<String> utensilios = p.getUtensilios() == null
                ? List.of()
                : p.getUtensilios().stream().map(u -> u.getNome()).toList();

        List<String> restricoes = p.getIngredientes() == null
                ? List.of()
                : p.getIngredientes().stream()
                        .filter(i -> i.getRestricoesAlimentares() != null)
                        .flatMap(i -> i.getRestricoesAlimentares().stream())
                        .map(RestricaoAlimentar::getNome)
                        .distinct()
                        .sorted()
                        .toList();

        return new PratoResponseDTO(
                p.getIdPrato(),
                p.getNome(),
                p.getPreco(),
                p.getTipo(),
                p.getTempoMedioPreparoMinuto(),
                fotoUrl("pratos", p.getIdPrato(), p.getFoto()),
                p.getRestaurante() == null ? null : p.getRestaurante().getIdRestaurante(),
                p.getRestaurante() == null ? null : p.getRestaurante().getNomeFantasia(),
                ingredientes,
                utensilios,
                restricoes
        );
    }

    public static ItemPedidoResponseDTO itemPedido(PedidoPratos item) {
        BigDecimal total = item.getPrecoUnitario() == null || item.getQuantidade() == null
                ? BigDecimal.ZERO
                : item.getPrecoUnitario().multiply(BigDecimal.valueOf(item.getQuantidade()));

        return new ItemPedidoResponseDTO(
                item.getIdPrato(),
                item.getPrato() == null ? null : item.getPrato().getNome(),
                item.getQuantidade(),
                item.getPrecoUnitario(),
                total
        );
    }

    public static PagamentoResponseDTO pagamento(Pagamento p) {
        if (p == null) {
            return null;
        }

        return new PagamentoResponseDTO(
                p.getIdPagamento(),
                p.getMetodo() == null ? null : p.getMetodo().name(),
                p.getStatus() == null ? null : p.getStatus().name(),
                p.getValorPago(),
                p.getCodigoAutorizacao(),
                p.getTransacaoGatewayId(),
                p.getMensagemRetorno(),
                p.getPedido() == null ? null : p.getPedido().getIdPedido()
        );
    }

    public static PedidoResponseDTO pedido(Pedido p, List<PedidoPratos> itens, Pagamento pagamento) {
        List<ItemPedidoResponseDTO> itensDto = itens == null
                ? List.of()
                : itens.stream().map(ResponseMapper::itemPedido).toList();

        return new PedidoResponseDTO(
                p.getIdPedido(),
                p.getStatus() == null ? null : p.getStatus().name(),
                p.getSubTotal(),
                p.getValorEntrega(),
                p.getValorDesconto(),
                p.getValorTotal(),
                p.getCriadoEm(),
                p.getPagamentoEm(),
                p.getPrevisaoEntrega(),
                p.getDespachoEm(),
                p.getEntregaEm(),
                p.getObservacao(),
                p.getUsuario() == null ? null : p.getUsuario().getIdUsuario(),
                p.getUsuario() == null ? null : p.getUsuario().getNome(),
                p.getRestaurante() == null ? null : p.getRestaurante().getIdRestaurante(),
                p.getRestaurante() == null ? null : p.getRestaurante().getNomeFantasia(),
                endereco(p.getEnderecoEntrega()),
                p.getEntregador() == null ? null : p.getEntregador().getIdEntregador(),
                p.getEntregador() == null ? null : p.getEntregador().getNome(),
                itensDto,
                pagamento(pagamento)
        );
    }

    public static NotificacaoResponseDTO notificacao(Notificacao n) {
        return new NotificacaoResponseDTO(
                n.getIdNotificacao(),
                n.getMensagem(),
                n.getStatusNotificacao() == null ? null : n.getStatusNotificacao().name(),
                n.getLido(),
                n.getHorarioEnvio(),
                n.getPedido() == null ? null : n.getPedido().getIdPedido(),
                n.getRestaurante() == null ? null : n.getRestaurante().getIdRestaurante()
        );
    }

    public static ComentarioResponseDTO comentario(Comentario c) {
        return new ComentarioResponseDTO(
                c.getIdComentario(),
                c.getNota(),
                c.getComentario(),
                c.getDataEnvio(),
                c.getUsuario() == null ? null : c.getUsuario().getIdUsuario(),
                c.getUsuario() == null ? null : c.getUsuario().getNome(),
                c.getPedido() == null ? null : c.getPedido().getIdPedido(),
                c.getRestaurante() == null ? null : c.getRestaurante().getIdRestaurante()
        );
    }

    public static EntregadorResponseDTO entregador(Entregador e) {
        return new EntregadorResponseDTO(
                e.getIdEntregador(),
                e.getNome(),
                e.getSobrenome(),
                e.getCpf(),
                e.getDataNascimento(),
                e.isAtivo(),
                fotoUrl("entregadores", e.getIdEntregador(), e.getFoto()),
                endereco(e.getEndereco())
        );
    }
}
