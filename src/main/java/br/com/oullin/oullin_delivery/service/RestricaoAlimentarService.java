package br.com.oullin.oullin_delivery.service;

import br.com.oullin.oullin_delivery.DTO.RestricaoAlimentarDTO;
import br.com.oullin.oullin_delivery.DTO.response.RestricaoAlimentarResponseDTO;
import br.com.oullin.oullin_delivery.exception.RecursoNaoEncontradoException;
import br.com.oullin.oullin_delivery.exception.RegraNegocioException;
import br.com.oullin.oullin_delivery.mapper.ResponseMapper;
import br.com.oullin.oullin_delivery.model.RestricaoAlimentar;
import br.com.oullin.oullin_delivery.model.Usuario;
import br.com.oullin.oullin_delivery.repository.RestricaoAlimentarRepository;
import br.com.oullin.oullin_delivery.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RestricaoAlimentarService {

    private final RestricaoAlimentarRepository restricaoAlimentarRepository;
    private final UsuarioRepository usuarioRepository;

    public RestricaoAlimentarService(RestricaoAlimentarRepository restricaoAlimentarRepository,
                                     UsuarioRepository usuarioRepository) {
        this.restricaoAlimentarRepository = restricaoAlimentarRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public List<RestricaoAlimentarResponseDTO> adicionarRestricoesAoUsuario(Long idUsuario,
                                                                            RestricaoAlimentarDTO dto) {

        Usuario usuario = buscarUsuario(idUsuario);

        if (dto.getNomesRestricoes() == null || dto.getNomesRestricoes().isEmpty()) {
            throw new RegraNegocioException("Informe pelo menos uma restrição alimentar");
        }

        RestricaoAlimentar.NivelSensibilidade nivel = resolverNivelSensibilidade(dto.getNivelSensibilidade());

        for (String nomeRestricao : dto.getNomesRestricoes()) {
            if (nomeRestricao == null || nomeRestricao.isBlank()) {
                continue;
            }

            String nomeNormalizado = nomeRestricao.trim();

            RestricaoAlimentar restricaoAlimentar = restricaoAlimentarRepository
                    .findByNomeIgnoreCase(nomeNormalizado)
                    .orElseGet(() -> {
                        RestricaoAlimentar novaRestricao = new RestricaoAlimentar();
                        novaRestricao.setNome(nomeNormalizado);
                        novaRestricao.setNivelSensibilidade(nivel);
                        novaRestricao.setContaminacaoCruzada(dto.isContaminacaoCruzada());
                        novaRestricao.setDescricao(dto.getDescricao());
                        return restricaoAlimentarRepository.save(novaRestricao);
                    });

            boolean jaVinculada = usuario.getRestricoesAlimentares().stream()
                    .anyMatch(r -> r.getIdRestricao() != null
                            && r.getIdRestricao().equals(restricaoAlimentar.getIdRestricao()));

            if (!jaVinculada) {
                usuario.getRestricoesAlimentares().add(restricaoAlimentar);
            }
        }

        usuarioRepository.save(usuario);

        return listarDoUsuario(idUsuario);
    }

    @Transactional(readOnly = true)
    public List<RestricaoAlimentarResponseDTO> listarDoUsuario(Long idUsuario) {
        Usuario usuario = buscarUsuario(idUsuario);

        return usuario.getRestricoesAlimentares().stream()
                .map(ResponseMapper::restricao)
                .toList();
    }

    @Transactional
    public void removerRestricao(Long idUsuario, Long idRestricao) {
        Usuario usuario = buscarUsuario(idUsuario);

        boolean removida = usuario.getRestricoesAlimentares()
                .removeIf(restricao -> idRestricao.equals(restricao.getIdRestricao()));

        if (!removida) {
            throw new RecursoNaoEncontradoException("O usuário não possui a restrição informada: " + idRestricao);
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

    private RestricaoAlimentar.NivelSensibilidade resolverNivelSensibilidade(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }

        for (RestricaoAlimentar.NivelSensibilidade nivel : RestricaoAlimentar.NivelSensibilidade.values()) {
            if (nivel.name().equalsIgnoreCase(valor.trim())) {
                return nivel;
            }
        }

        throw new RegraNegocioException("Nível de sensibilidade inválido: " + valor);
    }
}
