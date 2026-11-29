package br.com.oullin.oullin_delivery.service;

import br.com.oullin.oullin_delivery.DTO.EnderecoDTO;
import br.com.oullin.oullin_delivery.DTO.response.EnderecoResponseDTO;
import br.com.oullin.oullin_delivery.exception.RecursoNaoEncontradoException;
import br.com.oullin.oullin_delivery.exception.RegraNegocioException;
import br.com.oullin.oullin_delivery.mapper.ResponseMapper;
import br.com.oullin.oullin_delivery.model.Endereco;
import br.com.oullin.oullin_delivery.model.Usuario;
import br.com.oullin.oullin_delivery.repository.EnderecoRepository;
import br.com.oullin.oullin_delivery.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EnderecoService {

    private final EnderecoRepository enderecoRepository;
    private final UsuarioRepository usuarioRepository;

    public EnderecoService(EnderecoRepository enderecoRepository, UsuarioRepository usuarioRepository) {
        this.enderecoRepository = enderecoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public EnderecoResponseDTO cadastrarEndereco(Long idUsuario, EnderecoDTO dto) {

        Usuario usuario = buscarUsuario(idUsuario);
        String cep = normalizarCep(dto.getCep());
        validarCamposObrigatorios(dto);

        String numero = dto.getNumero().trim();

        // Busca pelo par CEP + número (o CEP sozinho pode ter vários endereços)
        Endereco endereco = enderecoRepository.findFirstByCepAndNumero(cep, numero)
                .orElseGet(() -> {
                    Endereco novoEndereco = new Endereco();
                    novoEndereco.setCep(cep);
                    novoEndereco.setLogradouro(dto.getLogradouro().trim());
                    novoEndereco.setNumero(numero);
                    novoEndereco.setBairro(dto.getBairro().trim());
                    novoEndereco.setCidade(dto.getCidade().trim());
                    novoEndereco.setEstado(dto.getEstado().trim());
                    novoEndereco.setComplementos(dto.getComplementos());
                    novoEndereco.setApelido(dto.getApelido());
                    novoEndereco.setLatitude(dto.getLatitude());
                    novoEndereco.setLongitude(dto.getLongitude());
                    return enderecoRepository.save(novoEndereco);
                });

        // FK da tabela associativa Usuario_Endereco
        boolean jaVinculado = usuario.getEnderecos().stream()
                .anyMatch(e -> e.getIdEndereco() != null
                        && e.getIdEndereco().equals(endereco.getIdEndereco()));

        if (!jaVinculado) {
            usuario.getEnderecos().add(endereco);
            usuarioRepository.save(usuario);
        }

        return ResponseMapper.endereco(endereco);
    }

    @Transactional(readOnly = true)
    public List<EnderecoResponseDTO> listarPorUsuario(Long idUsuario) {
        Usuario usuario = buscarUsuario(idUsuario);

        return usuario.getEnderecos().stream()
                .map(ResponseMapper::endereco)
                .toList();
    }

    @Transactional
    public void desvincular(Long idUsuario, Long idEndereco) {
        Usuario usuario = buscarUsuario(idUsuario);

        boolean removido = usuario.getEnderecos()
                .removeIf(endereco -> idEndereco.equals(endereco.getIdEndereco()));

        if (!removido) {
            throw new RecursoNaoEncontradoException("O usuário não possui o endereço informado: " + idEndereco);
        }

        usuarioRepository.save(usuario);
    }

    private Usuario buscarUsuario(Long idUsuario) {
        if (idUsuario == null) {
            throw new RegraNegocioException("O ID do usuário é obrigatório");
        }

        return usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado: " + idUsuario));
    }

    private String normalizarCep(String cep) {
        if (cep == null || cep.isBlank()) {
            throw new RegraNegocioException("Insira um CEP válido");
        }

        String cepNumerico = cep.replaceAll("\\D", "");

        if (cepNumerico.length() != 8) {
            throw new RegraNegocioException("O CEP deve conter exatamente 8 dígitos");
        }

        return cepNumerico;
    }

    private void validarCamposObrigatorios(EnderecoDTO dto) {
        validarCampo(dto.getLogradouro(), "logradouro");
        validarCampo(dto.getNumero(), "número");
        validarCampo(dto.getBairro(), "bairro");
        validarCampo(dto.getCidade(), "cidade");
        validarCampo(dto.getEstado(), "estado");
    }

    private void validarCampo(String valor, String nomeCampo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new RegraNegocioException("O campo " + nomeCampo + " é obrigatório");
        }
    }
}
