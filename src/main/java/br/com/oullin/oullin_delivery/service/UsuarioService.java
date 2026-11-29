package br.com.oullin.oullin_delivery.service;

import br.com.oullin.oullin_delivery.DTO.UsuarioDTO;
import br.com.oullin.oullin_delivery.DTO.request.AtualizarUsuarioDTO;
import br.com.oullin.oullin_delivery.DTO.response.UsuarioResponseDTO;
import br.com.oullin.oullin_delivery.exception.RecursoNaoEncontradoException;
import br.com.oullin.oullin_delivery.exception.RegraNegocioException;
import br.com.oullin.oullin_delivery.mapper.ResponseMapper;
import br.com.oullin.oullin_delivery.model.Usuario;
import br.com.oullin.oullin_delivery.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Locale;

@Service
public class UsuarioService {

    private static final long TAMANHO_MAXIMO_FOTO = 5L * 1024 * 1024;

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Usuario cadastrarUsuario(UsuarioDTO dto) {

        String email = dto.getEmail() == null ? null : dto.getEmail().trim().toLowerCase(Locale.ROOT);
        String cpf = dto.getCpf() == null ? null : dto.getCpf().replaceAll("\\D", "");
        String telefone = dto.getTelefone() == null ? null : dto.getTelefone().trim();

        if (cpf == null || cpf.length() != 11) {
            throw new RegraNegocioException("CPF inválido: informe exatamente 11 dígitos");
        }

        if (email != null && usuarioRepository.existsByEmail(email)) {
            throw new RegraNegocioException("Email já cadastrado");
        }

        if (telefone != null && usuarioRepository.existsByTelefone(telefone)) {
            throw new RegraNegocioException("Esse telefone já está cadastrado");
        }

        if (usuarioRepository.existsByCpf(cpf)) {
            throw new RegraNegocioException("Esse CPF já está cadastrado");
        }

        Usuario novoUsuario = new Usuario();

        novoUsuario.setNome(dto.getNome() == null ? null : dto.getNome().trim());
        novoUsuario.setSobrenome(dto.getSobrenome() == null ? null : dto.getSobrenome().trim());
        novoUsuario.setEmail(email);
        novoUsuario.setSenha(passwordEncoder.encode(dto.getSenha()));
        novoUsuario.setDataNascimento(dto.getDataNascimento());
        novoUsuario.setCpf(cpf);
        novoUsuario.setTelefone(telefone);
        novoUsuario.setAtivo(true);
        novoUsuario.setDataCadastroUsuario(LocalDateTime.now());

        if (dto.getProvedorLogin() != null && !dto.getProvedorLogin().isBlank()) {
            novoUsuario.setProvedorLogin(resolverProvedorLogin(dto.getProvedorLogin()));
            novoUsuario.setProviderId(dto.getProviderId());
        } else {
            novoUsuario.setProvedorLogin(Usuario.ProvedorLogin.Local);
            novoUsuario.setProviderId(null);
        }

        return usuarioRepository.save(novoUsuario);
    }

    @Transactional(readOnly = true)
    public UsuarioResponseDTO buscarPorId(Long idUsuario) {
        return ResponseMapper.usuario(buscarEntidade(idUsuario));
    }

    @Transactional(readOnly = true)
    public Usuario buscarEntidade(Long idUsuario) {
        return usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado: " + idUsuario));
    }

    @Transactional
    public UsuarioResponseDTO atualizar(Long idUsuario, AtualizarUsuarioDTO dto) {
        Usuario usuario = buscarEntidade(idUsuario);

        usuario.setNome(dto.getNome().trim());
        usuario.setSobrenome(dto.getSobrenome().trim());
        usuario.setTelefone(dto.getTelefone().trim());

        if (dto.getDataNascimento() != null) {
            usuario.setDataNascimento(dto.getDataNascimento());
        }

        if (dto.getSenha() != null && !dto.getSenha().isBlank()) {
            usuario.setSenha(passwordEncoder.encode(dto.getSenha()));
        }

        return ResponseMapper.usuario(usuarioRepository.save(usuario));
    }

    @Transactional
    public UsuarioResponseDTO atualizarFoto(Long idUsuario, MultipartFile arquivo) {
        Usuario usuario = buscarEntidade(idUsuario);
        usuario.setFoto(lerImagem(arquivo));
        return ResponseMapper.usuario(usuarioRepository.save(usuario));
    }

    @Transactional(readOnly = true)
    public byte[] buscarFoto(Long idUsuario) {
        Usuario usuario = buscarEntidade(idUsuario);

        if (usuario.getFoto() == null || usuario.getFoto().length == 0) {
            throw new RecursoNaoEncontradoException("O usuário não possui foto cadastrada");
        }

        return usuario.getFoto();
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

    private Usuario.ProvedorLogin resolverProvedorLogin(String valor) {
        for (Usuario.ProvedorLogin provedor : Usuario.ProvedorLogin.values()) {
            if (provedor.name().equalsIgnoreCase(valor.trim())) {
                return provedor;
            }
        }

        throw new RegraNegocioException("Provedor de login inválido: " + valor);
    }
}
