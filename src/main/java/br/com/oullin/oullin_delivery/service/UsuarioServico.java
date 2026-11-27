package br.com.oullin.oullin_delivery.service;

import br.com.oullin.oullin_delivery.DTO.CadastrarEnderecoDTO;
import br.com.oullin.oullin_delivery.DTO.CadastroUsuarioDTO;
import br.com.oullin.oullin_delivery.model.Endereco;
import br.com.oullin.oullin_delivery.model.Usuario;
import br.com.oullin.oullin_delivery.repository.EnderecoRepository;
import br.com.oullin.oullin_delivery.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UsuarioServico {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private EnderecoRepository enderecoRepository;

    public Usuario cadastrar(CadastroUsuarioDTO dto){
        if(dto.getEmail() != null && usuarioRepository.existsByEmail(dto.getEmail())){
            throw new RuntimeException("Email já cadastrado");
        }

        if(dto.getTelefone() != null && usuarioRepository.existsByTelefone(dto.getTelefone())){
            throw new RuntimeException("Esse telefone já está cadastrado");
        }

        if(dto.getCpf() != null && usuarioRepository.existsByCpf(dto.getCpf())){
            throw new RuntimeException("Esse cpf já está cadastrado");
        }
        Usuario novoUsuario = new Usuario();

        novoUsuario.setNome(dto.getNome());
        novoUsuario.setEmail(dto.getEmail());
        novoUsuario.setSenha(dto.getSenha()); // Dica: no futuro, aplicaremos criptografia (BCrypt) aqui!
        novoUsuario.setTelefone(dto.getTelefone());
        novoUsuario.setCpf(dto.getCpf());

        return usuarioRepository.save(novoUsuario);
    }

    public Endereco cadastrarEndereco(Long idUsuario, CadastrarEnderecoDTO dto){

        if(dto.getCep() == null || dto.getCep().trim().isEmpty()){
            throw new RuntimeException("Insira um valor válido");

        }

        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado!"));

        Endereco endereco = enderecoRepository.findByCep(dto.getCep())
                .orElseGet(() -> {
                    // Se não existe, cria um novo endereço e salva
                    Endereco novoEndereco = new Endereco();
                    novoEndereco.setCep(dto.getCep());
                    novoEndereco.setLogradouro(dto.getLogradouro()); // Lembre de garantir que seu DTO tem esses campos
                    novoEndereco.setNumero(dto.getNumero());
                    novoEndereco.setBairro(dto.getBairro());
                    novoEndereco.setCidade(dto.getCidade());
                    novoEndereco.setEstado(dto.getEstado());
                    novoEndereco.setComplementos(dto.getComplementos());
                    return enderecoRepository.save(novoEndereco);
                });

        if (!usuario.getEnderecos().contains(endereco)) {
            usuario.getEnderecos().add(endereco);
            usuarioRepository.save(usuario); // O Hibernate insere automaticamente na tabela usuario_endereco
        }


        return endereco;

    }

}
