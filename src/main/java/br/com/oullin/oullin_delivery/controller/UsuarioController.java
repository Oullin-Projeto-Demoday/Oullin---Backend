package br.com.oullin.oullin_delivery.controller;

import br.com.oullin.oullin_delivery.DTO.EnderecoDTO;
import br.com.oullin.oullin_delivery.DTO.PerfilAlimentarDTO;
import br.com.oullin.oullin_delivery.DTO.RestricaoAlimentarDTO;
import br.com.oullin.oullin_delivery.DTO.request.AtualizarUsuarioDTO;
import br.com.oullin.oullin_delivery.DTO.response.EnderecoResponseDTO;
import br.com.oullin.oullin_delivery.DTO.response.PerfilAlimentarResponseDTO;
import br.com.oullin.oullin_delivery.DTO.response.RestricaoAlimentarResponseDTO;
import br.com.oullin.oullin_delivery.DTO.response.UsuarioResponseDTO;
import br.com.oullin.oullin_delivery.security.UsuarioAtual;
import br.com.oullin.oullin_delivery.service.EnderecoService;
import br.com.oullin.oullin_delivery.service.PerfilAlimentarService;
import br.com.oullin.oullin_delivery.service.RestricaoAlimentarService;
import br.com.oullin.oullin_delivery.service.UsuarioService;
import br.com.oullin.oullin_delivery.util.ImagemUtil;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/usuarios/{idUsuario}")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final EnderecoService enderecoService;
    private final PerfilAlimentarService perfilAlimentarService;
    private final RestricaoAlimentarService restricaoAlimentarService;

    public UsuarioController(UsuarioService usuarioService,
                             EnderecoService enderecoService,
                             PerfilAlimentarService perfilAlimentarService,
                             RestricaoAlimentarService restricaoAlimentarService) {
        this.usuarioService = usuarioService;
        this.enderecoService = enderecoService;
        this.perfilAlimentarService = perfilAlimentarService;
        this.restricaoAlimentarService = restricaoAlimentarService;
    }

    @GetMapping
    public UsuarioResponseDTO buscar(@PathVariable Long idUsuario, Authentication authentication) {
        UsuarioAtual.validarAcesso(idUsuario, authentication);
        return usuarioService.buscarPorId(idUsuario);
    }

    @PutMapping
    public UsuarioResponseDTO atualizar(@PathVariable Long idUsuario,
                                        @Valid @RequestBody AtualizarUsuarioDTO dto,
                                        Authentication authentication) {
        UsuarioAtual.validarAcesso(idUsuario, authentication);
        return usuarioService.atualizar(idUsuario, dto);
    }

    @GetMapping("/foto")
    public ResponseEntity<byte[]> buscarFoto(@PathVariable Long idUsuario, Authentication authentication) {
        UsuarioAtual.validarAcesso(idUsuario, authentication);
        byte[] foto = usuarioService.buscarFoto(idUsuario);

        return ResponseEntity.ok()
                .contentType(ImagemUtil.tipoDaImagem(foto))
                .header(HttpHeaders.CACHE_CONTROL, "max-age=3600")
                .body(foto);
    }

    @PostMapping(value = "/foto", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public UsuarioResponseDTO enviarFoto(@PathVariable Long idUsuario,
                                         @RequestParam("arquivo") MultipartFile arquivo,
                                         Authentication authentication) {
        UsuarioAtual.validarAcesso(idUsuario, authentication);
        return usuarioService.atualizarFoto(idUsuario, arquivo);
    }

    @GetMapping("/enderecos")
    public List<EnderecoResponseDTO> listarEnderecos(@PathVariable Long idUsuario, Authentication authentication) {
        UsuarioAtual.validarAcesso(idUsuario, authentication);
        return enderecoService.listarPorUsuario(idUsuario);
    }

    @PostMapping("/enderecos")
    @ResponseStatus(HttpStatus.CREATED)
    public EnderecoResponseDTO cadastrarEndereco(@PathVariable Long idUsuario,
                                                 @Valid @RequestBody EnderecoDTO dto,
                                                 Authentication authentication) {
        UsuarioAtual.validarAcesso(idUsuario, authentication);
        return enderecoService.cadastrarEndereco(idUsuario, dto);
    }

    @DeleteMapping("/enderecos/{idEndereco}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removerEndereco(@PathVariable Long idUsuario,
                                @PathVariable Long idEndereco,
                                Authentication authentication) {
        UsuarioAtual.validarAcesso(idUsuario, authentication);
        enderecoService.desvincular(idUsuario, idEndereco);
    }

    @GetMapping("/perfil-alimentar")
    public PerfilAlimentarResponseDTO buscarPerfil(@PathVariable Long idUsuario, Authentication authentication) {
        UsuarioAtual.validarAcesso(idUsuario, authentication);
        return perfilAlimentarService.buscarPorUsuario(idUsuario);
    }

    @PutMapping("/perfil-alimentar")
    public PerfilAlimentarResponseDTO salvarPerfil(@PathVariable Long idUsuario,
                                                   @Valid @RequestBody PerfilAlimentarDTO dto,
                                                   Authentication authentication) {
        UsuarioAtual.validarAcesso(idUsuario, authentication);
        return perfilAlimentarService.cadastraPerfilAlimentar(idUsuario, dto);
    }

    @GetMapping("/restricoes")
    public List<RestricaoAlimentarResponseDTO> listarRestricoes(@PathVariable Long idUsuario,
                                                                Authentication authentication) {
        UsuarioAtual.validarAcesso(idUsuario, authentication);
        return restricaoAlimentarService.listarDoUsuario(idUsuario);
    }

    @PostMapping("/restricoes")
    @ResponseStatus(HttpStatus.CREATED)
    public List<RestricaoAlimentarResponseDTO> adicionarRestricoes(@PathVariable Long idUsuario,
                                                                   @Valid @RequestBody RestricaoAlimentarDTO dto,
                                                                   Authentication authentication) {
        UsuarioAtual.validarAcesso(idUsuario, authentication);
        return restricaoAlimentarService.adicionarRestricoesAoUsuario(idUsuario, dto);
    }

    @DeleteMapping("/restricoes/{idRestricao}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removerRestricao(@PathVariable Long idUsuario,
                                 @PathVariable Long idRestricao,
                                 Authentication authentication) {
        UsuarioAtual.validarAcesso(idUsuario, authentication);
        restricaoAlimentarService.removerRestricao(idUsuario, idRestricao);
    }
}
