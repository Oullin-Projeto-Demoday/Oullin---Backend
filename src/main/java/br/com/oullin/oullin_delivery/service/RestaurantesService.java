package br.com.oullin.oullin_delivery.service;

import br.com.oullin.oullin_delivery.DTO.RestaurantesDTO;
import br.com.oullin.oullin_delivery.DTO.response.PaginaResponseDTO;
import br.com.oullin.oullin_delivery.DTO.response.RestauranteResponseDTO;
import br.com.oullin.oullin_delivery.DTO.response.RestauranteResumoDTO;
import br.com.oullin.oullin_delivery.exception.RecursoNaoEncontradoException;
import br.com.oullin.oullin_delivery.exception.RegraNegocioException;
import br.com.oullin.oullin_delivery.mapper.ResponseMapper;
import br.com.oullin.oullin_delivery.model.Endereco;
import br.com.oullin.oullin_delivery.model.Pagamento;
import br.com.oullin.oullin_delivery.model.Restaurantes;
import br.com.oullin.oullin_delivery.model.RestaurantesPagamento;
import br.com.oullin.oullin_delivery.repository.EnderecoRepository;
import br.com.oullin.oullin_delivery.repository.PagamentoRepository;
import br.com.oullin.oullin_delivery.repository.RestauranteRepository;
import br.com.oullin.oullin_delivery.repository.RestaurantesPagamentoRepository;
import br.com.oullin.oullin_delivery.repository.UsuarioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Locale;

@Service
public class RestaurantesService {

    private static final long TAMANHO_MAXIMO_FOTO = 5L * 1024 * 1024;

    private final RestauranteRepository restauranteRepository;
    private final EnderecoRepository enderecoRepository;
    private final PagamentoRepository pagamentoRepository;
    private final RestaurantesPagamentoRepository restaurantesPagamentoRepository;
    private final UsuarioRepository usuarioRepository;

    public RestaurantesService(RestauranteRepository restauranteRepository,
                               EnderecoRepository enderecoRepository,
                               PagamentoRepository pagamentoRepository,
                               RestaurantesPagamentoRepository restaurantesPagamentoRepository,
                               UsuarioRepository usuarioRepository) {
        this.restauranteRepository = restauranteRepository;
        this.enderecoRepository = enderecoRepository;
        this.pagamentoRepository = pagamentoRepository;
        this.restaurantesPagamentoRepository = restaurantesPagamentoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public PaginaResponseDTO<RestauranteResumoDTO> listar(String q, String status, Long idUsuario, Pageable pageable) {
        if (idUsuario != null && !usuarioRepository.existsById(idUsuario)) {
            throw new RecursoNaoEncontradoException("Usuário não encontrado: " + idUsuario);
        }

        Restaurantes.StatusOperacionais statusResolvido = status == null || status.isBlank()
                ? null
                : resolverStatus(status);
        Page<Restaurantes> pagina = restauranteRepository.buscarComFiltros(
                idUsuario,
                statusResolvido,
                q == null || q.isBlank() ? null : q.trim(),
                pageable);

        return PaginaResponseDTO.de(pagina, ResponseMapper::restauranteResumo);
    }

    @Transactional(readOnly = true)
    public RestauranteResponseDTO buscarPorId(Long idRestaurante) {
        return ResponseMapper.restaurante(buscarEntidade(idRestaurante));
    }

    @Transactional(readOnly = true)
    public Restaurantes buscarEntidade(Long idRestaurante) {
        return restauranteRepository.findById(idRestaurante)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Restaurante não encontrado: " + idRestaurante));
    }

    @Transactional
    public RestauranteResponseDTO cadastrarRestaurantes(RestaurantesDTO dto) {
        String cnpj = normalizarCnpj(dto.getCnpj());

        if (restauranteRepository.existsByCnpj(cnpj)) {
            throw new RegraNegocioException("Já existe um restaurante cadastrado com o CNPJ: " + cnpj);
        }

        if (!Boolean.TRUE.equals(dto.getAceiteTermos())) {
            throw new RegraNegocioException("É necessário aceitar os termos para cadastrar o restaurante");
        }

        if (dto.getTaxaComissaoPlataforma() == null) {
            throw new RegraNegocioException("A taxa de comissão da plataforma é obrigatória");
        }

        Restaurantes novoRestaurante = new Restaurantes();
        novoRestaurante.setCnpj(cnpj);
        novoRestaurante.setDataCadastroRestaurante(LocalDateTime.now());
        aplicarDados(novoRestaurante, dto);
        novoRestaurante.setStatus(resolverStatus(dto.getStatusOperacionais()));

        if (dto.getIdEndereco() != null) {
            novoRestaurante.setEndereco(buscarEndereco(dto.getIdEndereco()));
        }

        // saveAndFlush garante que o restaurante exista antes dos vínculos em Restaurantes_Pagamento
        Restaurantes restauranteSalvo = restauranteRepository.saveAndFlush(novoRestaurante);

        if (dto.getIdsPagamentos() != null) {
            for (Long idPagamento : new LinkedHashSet<>(dto.getIdsPagamentos())) {
                if (idPagamento == null || restaurantesPagamentoRepository
                        .existsByIdRestauranteAndIdPagamento(restauranteSalvo.getIdRestaurante(), idPagamento)) {
                    continue;
                }

                Pagamento pagamento = pagamentoRepository.findById(idPagamento)
                        .orElseThrow(() -> new RecursoNaoEncontradoException("Pagamento não encontrado: " + idPagamento));

                RestaurantesPagamento vinculo = new RestaurantesPagamento();
                vinculo.setIdRestaurante(restauranteSalvo.getIdRestaurante());
                vinculo.setIdPagamento(pagamento.getIdPagamento());
                vinculo.setRestaurante(restauranteSalvo);
                vinculo.setPagamento(pagamento);
                restaurantesPagamentoRepository.save(vinculo);
            }
        }

        return ResponseMapper.restaurante(restauranteSalvo);
    }

    @Transactional
    public RestauranteResponseDTO atualizar(Long idRestaurante, RestaurantesDTO dto) {
        Restaurantes restaurante = buscarEntidade(idRestaurante);

        if (dto.getCnpj() != null && !dto.getCnpj().isBlank()) {
            String cnpj = normalizarCnpj(dto.getCnpj());

            if (!cnpj.equals(restaurante.getCnpj()) && restauranteRepository.existsByCnpj(cnpj)) {
                throw new RegraNegocioException("Já existe um restaurante cadastrado com o CNPJ: " + cnpj);
            }

            restaurante.setCnpj(cnpj);
        }

        aplicarDados(restaurante, dto);

        if (dto.getStatusOperacionais() != null && !dto.getStatusOperacionais().isBlank()) {
            restaurante.setStatus(resolverStatus(dto.getStatusOperacionais()));
        }

        if (dto.getIdEndereco() != null) {
            restaurante.setEndereco(buscarEndereco(dto.getIdEndereco()));
        }

        return ResponseMapper.restaurante(restauranteRepository.save(restaurante));
    }

    @Transactional
    public RestauranteResponseDTO alterarStatus(Long idRestaurante, String status) {
        Restaurantes restaurante = buscarEntidade(idRestaurante);
        restaurante.setStatus(resolverStatus(status));
        return ResponseMapper.restaurante(restauranteRepository.save(restaurante));
    }

    @Transactional
    public RestauranteResponseDTO atualizarFoto(Long idRestaurante, MultipartFile arquivo) {
        Restaurantes restaurante = buscarEntidade(idRestaurante);
        restaurante.setFoto(lerImagem(arquivo));
        return ResponseMapper.restaurante(restauranteRepository.save(restaurante));
    }

    @Transactional(readOnly = true)
    public byte[] buscarFoto(Long idRestaurante) {
        Restaurantes restaurante = buscarEntidade(idRestaurante);

        if (restaurante.getFoto() == null || restaurante.getFoto().length == 0) {
            throw new RecursoNaoEncontradoException("O restaurante não possui foto cadastrada");
        }

        return restaurante.getFoto();
    }

    private void aplicarDados(Restaurantes restaurante, RestaurantesDTO dto) {
        if (dto.getNomeFantasia() != null) {
            restaurante.setNomeFantasia(dto.getNomeFantasia().trim());
        }
        if (dto.getRazaoSocial() != null) {
            restaurante.setRazaoSocial(dto.getRazaoSocial().trim());
        }
        if (dto.getMarca() != null) {
            restaurante.setMarca(dto.getMarca().trim());
        }
        if (dto.getAtivo() != null) {
            restaurante.setAtivo(dto.getAtivo());
        }
        if (dto.getAceiteTermos() != null) {
            restaurante.setAceiteTermos(dto.getAceiteTermos());
        }
        if (dto.getVersaoTermos() != null) {
            restaurante.setVersaoTermos(dto.getVersaoTermos());
        }
        if (dto.getTaxaComissaoPlataforma() != null) {
            restaurante.setTaxaComissaoPlataforma(dto.getTaxaComissaoPlataforma());
        }
        if (dto.getTaxaEntrega() != null) {
            restaurante.setTaxaEntrega(dto.getTaxaEntrega());
        }
        if (dto.getTempoEntregaMinuto() != null) {
            restaurante.setTempoEntregaMinuto(dto.getTempoEntregaMinuto());
        }
        if (dto.getPedidoMinimo() != null) {
            restaurante.setPedidoMinimo(dto.getPedidoMinimo());
        }
        if (restaurante.getTaxaEntrega() == null) {
            restaurante.setTaxaEntrega(BigDecimal.ZERO);
        }
    }

    private String normalizarCnpj(String cnpj) {
        if (cnpj == null || cnpj.isBlank()) {
            throw new RegraNegocioException("O CNPJ é obrigatório");
        }

        String cnpjNumerico = cnpj.replaceAll("\\D", "");

        if (cnpjNumerico.length() != 14) {
            throw new RegraNegocioException("O CNPJ deve conter exatamente 14 dígitos");
        }

        return cnpjNumerico;
    }

    private Endereco buscarEndereco(Long idEndereco) {
        return enderecoRepository.findById(idEndereco)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Endereço não encontrado: " + idEndereco));
    }

    private Restaurantes.StatusOperacionais resolverStatus(String status) {
        if (status == null || status.isBlank()) {
            return Restaurantes.StatusOperacionais.FECHADO;
        }

        try {
            return Restaurantes.StatusOperacionais.valueOf(status.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new RegraNegocioException("Status operacional inválido: " + status);
        }
    }

    private byte[] lerImagem(MultipartFile arquivo) {
        if (arquivo == null || arquivo.isEmpty()) {
            throw new RegraNegocioException("Envie um arquivo de imagem");
        }

        if (arquivo.getSize() > TAMANHO_MAXIMO_FOTO) {
            throw new RegraNegocioException("A imagem deve ter no máximo 5 MB");
        }

        String tipo = arquivo.getContentType();
        if (tipo == null || !tipo.startsWith("image/")) {
            throw new RegraNegocioException("O arquivo enviado não é uma imagem válida");
        }

        try {
            return arquivo.getBytes();
        } catch (IOException e) {
            throw new RegraNegocioException("Não foi possível ler o arquivo enviado");
        }
    }
}
