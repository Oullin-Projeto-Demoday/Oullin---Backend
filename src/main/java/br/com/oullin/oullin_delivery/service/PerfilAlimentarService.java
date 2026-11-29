package br.com.oullin.oullin_delivery.service;

import br.com.oullin.oullin_delivery.DTO.PerfilAlimentarDTO;
import br.com.oullin.oullin_delivery.DTO.response.PerfilAlimentarResponseDTO;
import br.com.oullin.oullin_delivery.exception.RecursoNaoEncontradoException;
import br.com.oullin.oullin_delivery.exception.RegraNegocioException;
import br.com.oullin.oullin_delivery.mapper.ResponseMapper;
import br.com.oullin.oullin_delivery.model.PerfilAlimentar;
import br.com.oullin.oullin_delivery.model.PreferenciaAlimentar;
import br.com.oullin.oullin_delivery.model.Usuario;
import br.com.oullin.oullin_delivery.repository.PerfilAlimentarRepository;
import br.com.oullin.oullin_delivery.repository.PreferenciaAlimentarRepository;
import br.com.oullin.oullin_delivery.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;

@Service
public class PerfilAlimentarService {

    private final PerfilAlimentarRepository perfilAlimentarRepository;
    private final PreferenciaAlimentarRepository preferenciaAlimentarRepository;
    private final UsuarioRepository usuarioRepository;

    public PerfilAlimentarService(PerfilAlimentarRepository perfilAlimentarRepository,
                                  PreferenciaAlimentarRepository preferenciaAlimentarRepository,
                                  UsuarioRepository usuarioRepository) {
        this.perfilAlimentarRepository = perfilAlimentarRepository;
        this.preferenciaAlimentarRepository = preferenciaAlimentarRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public PerfilAlimentarResponseDTO cadastraPerfilAlimentar(Long idUsuario, PerfilAlimentarDTO dto) {

        Long idUsuarioFinal = idUsuario != null ? idUsuario : dto.getIdUsuario();

        if (idUsuarioFinal == null) {
            throw new RegraNegocioException("O ID do usuário é obrigatório para vincular o perfil alimentar");
        }

        Usuario usuario = usuarioRepository.findById(idUsuarioFinal)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado: " + idUsuarioFinal));

        PerfilAlimentar perfilAlimentar = perfilAlimentarRepository.findByUsuarioIdUsuario(idUsuarioFinal)
                .orElseGet(PerfilAlimentar::new);

        perfilAlimentar.setUsuario(usuario);

        if (dto.getPreferenciasAlimentares() != null) {
            // PUT substitui a lista atual pelas preferências enviadas
            perfilAlimentar.getPreferenciasAlimentares().clear();

            for (String nomePreferencia : new LinkedHashSet<>(dto.getPreferenciasAlimentares())) {
                if (nomePreferencia == null || nomePreferencia.isBlank()) {
                    continue;
                }

                String nomeNormalizado = nomePreferencia.trim();

                PreferenciaAlimentar preferenciaAlimentar = preferenciaAlimentarRepository
                        .findByNomeIgnoreCase(nomeNormalizado)
                        .orElseGet(() -> {
                            PreferenciaAlimentar novaPreferencia = new PreferenciaAlimentar();
                            novaPreferencia.setNome(nomeNormalizado);
                            return preferenciaAlimentarRepository.save(novaPreferencia);
                        });

                boolean jaVinculada = perfilAlimentar.getPreferenciasAlimentares().stream()
                        .anyMatch(p -> p.getIdPreferenciaAlimentar() != null
                                && p.getIdPreferenciaAlimentar().equals(preferenciaAlimentar.getIdPreferenciaAlimentar()));

                if (!jaVinculada) {
                    perfilAlimentar.getPreferenciasAlimentares().add(preferenciaAlimentar);
                }
            }
        }

        if (dto.getProcuraDia() != null) {
            perfilAlimentar.setProcuraDia(dto.getProcuraDia());
        }

        PerfilAlimentar perfilSalvo = perfilAlimentarRepository.save(perfilAlimentar);
        return ResponseMapper.perfil(perfilSalvo);
    }

    @Transactional(readOnly = true)
    public PerfilAlimentarResponseDTO buscarPorUsuario(Long idUsuario) {
        PerfilAlimentar perfil = perfilAlimentarRepository.findByUsuarioIdUsuario(idUsuario)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "O usuário ainda não possui perfil alimentar cadastrado"));

        return ResponseMapper.perfil(perfil);
    }
}
