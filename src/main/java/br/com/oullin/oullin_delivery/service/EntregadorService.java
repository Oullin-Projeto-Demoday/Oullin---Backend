package br.com.oullin.oullin_delivery.service;

import br.com.oullin.oullin_delivery.DTO.request.EntregadorRequestDTO;
import br.com.oullin.oullin_delivery.DTO.response.EntregadorResponseDTO;
import br.com.oullin.oullin_delivery.exception.RecursoNaoEncontradoException;
import br.com.oullin.oullin_delivery.exception.RegraNegocioException;
import br.com.oullin.oullin_delivery.mapper.ResponseMapper;
import br.com.oullin.oullin_delivery.model.Endereco;
import br.com.oullin.oullin_delivery.model.Entregador;
import br.com.oullin.oullin_delivery.repository.EnderecoRepository;
import br.com.oullin.oullin_delivery.repository.EntregadorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class EntregadorService {

    private static final long TAMANHO_MAXIMO_FOTO = 5L * 1024 * 1024;

    private final EntregadorRepository entregadorRepository;
    private final EnderecoRepository enderecoRepository;

    public EntregadorService(EntregadorRepository entregadorRepository,
                             EnderecoRepository enderecoRepository) {
        this.entregadorRepository = entregadorRepository;
        this.enderecoRepository = enderecoRepository;
    }

    @Transactional(readOnly = true)
    public List<EntregadorResponseDTO> listar(String nome, boolean apenasAtivos) {
        List<Entregador> entregadores;

        if (nome != null && !nome.isBlank()) {
            entregadores = entregadorRepository.findByNomeContainingIgnoreCase(nome.trim());
        } else if (apenasAtivos) {
            entregadores = entregadorRepository.findByAtivoTrue();
        } else {
            entregadores = entregadorRepository.findAll();
        }

        return entregadores.stream().map(ResponseMapper::entregador).toList();
    }

    @Transactional(readOnly = true)
    public EntregadorResponseDTO buscarPorId(Long idEntregador) {
        return ResponseMapper.entregador(buscarEntidade(idEntregador));
    }

    @Transactional
    public EntregadorResponseDTO criar(EntregadorRequestDTO dto) {
        String cpf = normalizarCpf(dto.getCpf());

        if (entregadorRepository.existsByCpf(cpf)) {
            throw new RegraNegocioException("Já existe um entregador cadastrado com esse CPF");
        }

        Entregador entregador = new Entregador();
        entregador.setCpf(cpf);
        entregador.setDataCadastro(LocalDateTime.now());
        aplicarDados(entregador, dto);

        return ResponseMapper.entregador(entregadorRepository.save(entregador));
    }

    @Transactional
    public EntregadorResponseDTO atualizar(Long idEntregador, EntregadorRequestDTO dto) {
        Entregador entregador = buscarEntidade(idEntregador);

        String cpf = normalizarCpf(dto.getCpf());

        if (!cpf.equals(entregador.getCpf()) && entregadorRepository.existsByCpf(cpf)) {
            throw new RegraNegocioException("Já existe um entregador cadastrado com esse CPF");
        }

        entregador.setCpf(cpf);
        aplicarDados(entregador, dto);

        return ResponseMapper.entregador(entregadorRepository.save(entregador));
    }

    @Transactional
    public EntregadorResponseDTO atualizarFoto(Long idEntregador, MultipartFile arquivo) {
        Entregador entregador = buscarEntidade(idEntregador);
        entregador.setFoto(lerImagem(arquivo));
        return ResponseMapper.entregador(entregadorRepository.save(entregador));
    }

    @Transactional(readOnly = true)
    public byte[] buscarFoto(Long idEntregador) {
        Entregador entregador = buscarEntidade(idEntregador);

        if (entregador.getFoto() == null || entregador.getFoto().length == 0) {
            throw new RecursoNaoEncontradoException("O entregador não possui foto cadastrada");
        }

        return entregador.getFoto();
    }

    private Entregador buscarEntidade(Long idEntregador) {
        return entregadorRepository.findById(idEntregador)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Entregador não encontrado: " + idEntregador));
    }

    private void aplicarDados(Entregador entregador, EntregadorRequestDTO dto) {
        Endereco endereco = enderecoRepository.findById(dto.getIdEndereco())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Endereço não encontrado: " + dto.getIdEndereco()));

        entregador.setNome(dto.getNome().trim());
        entregador.setSobrenome(dto.getSobrenome().trim());
        entregador.setDataNascimento(dto.getDataNascimento());
        entregador.setAtivo(dto.isAtivo());
        entregador.setEndereco(endereco);
    }

    private String normalizarCpf(String cpf) {
        if (cpf == null || cpf.isBlank()) {
            throw new RegraNegocioException("O CPF é obrigatório");
        }

        String cpfNumerico = cpf.replaceAll("\\D", "");

        if (cpfNumerico.length() != 11) {
            throw new RegraNegocioException("O CPF deve conter exatamente 11 dígitos");
        }

        return cpfNumerico;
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
