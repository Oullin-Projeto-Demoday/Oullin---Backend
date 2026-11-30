package br.com.oullin.oullin_delivery.service;

import br.com.oullin.oullin_delivery.DTO.request.PratoRequestDTO;
import br.com.oullin.oullin_delivery.DTO.response.PratoResponseDTO;
import br.com.oullin.oullin_delivery.exception.RecursoNaoEncontradoException;
import br.com.oullin.oullin_delivery.exception.RegraNegocioException;
import br.com.oullin.oullin_delivery.mapper.ResponseMapper;
import br.com.oullin.oullin_delivery.model.Ingrediente;
import br.com.oullin.oullin_delivery.model.Pratos;
import br.com.oullin.oullin_delivery.model.Restaurantes;
import br.com.oullin.oullin_delivery.model.Utensilios;
import br.com.oullin.oullin_delivery.repository.IngredienteRepository;
import br.com.oullin.oullin_delivery.repository.PratosRepository;
import br.com.oullin.oullin_delivery.repository.RestauranteRepository;
import br.com.oullin.oullin_delivery.repository.UtensiliosRepository;
import br.com.oullin.oullin_delivery.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PratosService {

    private static final long TAMANHO_MAXIMO_FOTO = 5L * 1024 * 1024;

    private final PratosRepository pratosRepository;
    private final RestauranteRepository restauranteRepository;
    private final IngredienteRepository ingredienteRepository;
    private final UtensiliosRepository utensiliosRepository;
    private final UsuarioRepository usuarioRepository;

    public PratosService(PratosRepository pratosRepository,
                         RestauranteRepository restauranteRepository,
                         IngredienteRepository ingredienteRepository,
                         UtensiliosRepository utensiliosRepository,
                         UsuarioRepository usuarioRepository) {
        this.pratosRepository = pratosRepository;
        this.restauranteRepository = restauranteRepository;
        this.ingredienteRepository = ingredienteRepository;
        this.utensiliosRepository = utensiliosRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<PratoResponseDTO> listar(Long idRestaurante,
                                         String restricao,
                                         String ingrediente,
                                         String utensilio,
                                         String q,
                                         Long idUsuario) {

        var usuario = idUsuario == null ? null : usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado: " + idUsuario));
        Set<Long> restricoesUsuario = usuario == null
                ? Set.of()
                : usuario.getRestricoesAlimentares().stream()
                        .map(r -> r.getIdRestricao())
                        .collect(Collectors.toSet());

        List<Pratos> pratos;

        if (restricao != null && !restricao.isBlank()) {
            pratos = pratosRepository.filtroPratos(restricao.trim());
        } else if (ingrediente != null && !ingrediente.isBlank()) {
            pratos = pratosRepository.findByIngredientesNomeContainingIgnoreCase(ingrediente.trim());
        } else if (utensilio != null && !utensilio.isBlank()) {
            pratos = pratosRepository.findByUtensiliosNomeContainingIgnoreCase(utensilio.trim());
        } else if (idRestaurante != null) {
            pratos = pratosRepository.findByRestaurante_IdRestaurante(idRestaurante);
        } else if (q != null && !q.isBlank()) {
            pratos = pratosRepository.findByNomeContainingIgnoreCase(q.trim());
        } else {
            pratos = pratosRepository.findAll();
        }

        return pratos.stream()
                .filter(prato -> idRestaurante == null
                        || (prato.getRestaurante() != null
                        && idRestaurante.equals(prato.getRestaurante().getIdRestaurante())))
                .filter(prato -> q == null || q.isBlank()
                        || (prato.getNome() != null
                        && prato.getNome().toLowerCase().contains(q.trim().toLowerCase())))
                .filter(prato -> idUsuario == null || pratoSeguroParaUsuario(prato, restricoesUsuario))
                .map(ResponseMapper::prato)
                .toList();
    }

    private boolean pratoSeguroParaUsuario(Pratos prato, Set<Long> restricoesUsuario) {
        if (restricoesUsuario == null || restricoesUsuario.isEmpty()) {
            return true;
        }

        return prato.getIngredientes().stream()
                .filter(ingrediente -> ingrediente.getRestricoesAlimentares() != null)
                .flatMap(ingrediente -> ingrediente.getRestricoesAlimentares().stream())
                .noneMatch(restricao -> restricoesUsuario.contains(restricao.getIdRestricao()));
    }

    @Transactional(readOnly = true)
    public PratoResponseDTO buscarPorId(Long idPrato, Long idUsuario) {
        Pratos prato = buscarEntidade(idPrato);
        if (idUsuario != null) {
            var usuario = usuarioRepository.findById(idUsuario)
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado: " + idUsuario));
            Set<Long> restricoesUsuario = usuario.getRestricoesAlimentares().stream()
                    .map(restricao -> restricao.getIdRestricao())
                    .collect(Collectors.toSet());
            if (!pratoSeguroParaUsuario(prato, restricoesUsuario)) {
                throw new RecursoNaoEncontradoException("Prato não encontrado");
            }
        }
        return ResponseMapper.prato(prato);
    }

    @Transactional(readOnly = true)
    public Pratos buscarEntidade(Long idPrato) {
        return pratosRepository.findById(idPrato)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Prato não encontrado: " + idPrato));
    }

    @Transactional
    public PratoResponseDTO criar(Long idRestaurante, PratoRequestDTO dto) {
        Restaurantes restaurante = restauranteRepository.findById(idRestaurante)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Restaurante não encontrado: " + idRestaurante));

        Pratos prato = new Pratos();
        prato.setRestaurante(restaurante);
        aplicarDados(prato, dto);

        return ResponseMapper.prato(pratosRepository.save(prato));
    }

    @Transactional
    public PratoResponseDTO atualizar(Long idPrato, PratoRequestDTO dto) {
        Pratos prato = buscarEntidade(idPrato);
        aplicarDados(prato, dto);
        return ResponseMapper.prato(pratosRepository.save(prato));
    }

    @Transactional
    public void remover(Long idPrato) {
        pratosRepository.delete(buscarEntidade(idPrato));
    }

    @Transactional
    public PratoResponseDTO atualizarFoto(Long idPrato, MultipartFile arquivo) {
        Pratos prato = buscarEntidade(idPrato);
        prato.setFoto(lerImagem(arquivo));
        return ResponseMapper.prato(pratosRepository.save(prato));
    }

    @Transactional(readOnly = true)
    public byte[] buscarFoto(Long idPrato) {
        Pratos prato = buscarEntidade(idPrato);

        if (prato.getFoto() == null || prato.getFoto().length == 0) {
            throw new RecursoNaoEncontradoException("O prato não possui foto cadastrada");
        }

        return prato.getFoto();
    }

    private void aplicarDados(Pratos prato, PratoRequestDTO dto) {
        prato.setNome(dto.getNome().trim());
        prato.setPreco(dto.getPreco());
        prato.setTempoMedioPreparoMinuto(dto.getTempoMedioPreparoMinuto());
        prato.setTipo(dto.getTipo() == null ? null : dto.getTipo().trim());
        sincronizarIngredientes(prato, dto.getIngredientes());
        sincronizarUtensilios(prato, dto.getUtensilios());
    }

    private void sincronizarIngredientes(Pratos prato, List<String> nomes) {
        prato.getIngredientes().clear();

        if (nomes == null) {
            return;
        }

        for (String nome : new LinkedHashSet<>(nomes)) {
            if (nome == null || nome.isBlank()) {
                continue;
            }

            String normalizado = nome.trim();
            Ingrediente ingrediente = ingredienteRepository.findByNomeIgnoreCase(normalizado)
                    .orElseGet(() -> {
                        Ingrediente novo = new Ingrediente();
                        novo.setNome(normalizado);
                        return ingredienteRepository.save(novo);
                    });

            prato.getIngredientes().add(ingrediente);
        }
    }

    private void sincronizarUtensilios(Pratos prato, List<String> nomes) {
        prato.getUtensilios().clear();

        if (nomes == null) {
            return;
        }

        for (String nome : new LinkedHashSet<>(nomes)) {
            if (nome == null || nome.isBlank()) {
                continue;
            }

            String normalizado = nome.trim();
            Utensilios utensilio = utensiliosRepository.findByNomeIgnoreCase(normalizado)
                    .orElseGet(() -> {
                        Utensilios novo = new Utensilios();
                        novo.setNome(normalizado);
                        return utensiliosRepository.save(novo);
                    });

            prato.getUtensilios().add(utensilio);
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
