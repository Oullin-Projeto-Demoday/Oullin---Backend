package br.com.oullin.oullin_delivery.controller;

import br.com.oullin.oullin_delivery.DTO.request.PratoRequestDTO;
import br.com.oullin.oullin_delivery.DTO.response.PratoResponseDTO;
import br.com.oullin.oullin_delivery.service.PratosService;
import br.com.oullin.oullin_delivery.security.UsuarioAtual;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
public class PratosController {

    private final PratosService pratosService;

    public PratosController(PratosService pratosService) {
        this.pratosService = pratosService;
    }

    @GetMapping("/pratos")
    public List<PratoResponseDTO> listar(
            @RequestParam(required = false) Long idRestaurante,
            @RequestParam(required = false) String restricao,
            @RequestParam(required = false) String ingrediente,
            @RequestParam(required = false) String utensilio,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long idUsuario,
            Authentication authentication) {

        if (idUsuario != null) {
            UsuarioAtual.validarAcesso(idUsuario, authentication);
        }

        return pratosService.listar(idRestaurante, restricao, ingrediente, utensilio, q, idUsuario);
    }

    @GetMapping("/pratos/{idPrato}")
    public PratoResponseDTO buscar(@PathVariable Long idPrato,
                                   @RequestParam(required = false) Long idUsuario,
                                   Authentication authentication) {
        if (idUsuario != null) {
            UsuarioAtual.validarAcesso(idUsuario, authentication);
        }
        return pratosService.buscarPorId(idPrato, idUsuario);
    }

    @GetMapping("/restaurantes/{idRestaurante}/pratos")
    public List<PratoResponseDTO> cardapio(@PathVariable Long idRestaurante,
                                           @RequestParam(required = false) Long idUsuario,
                                           Authentication authentication) {
        if (idUsuario != null) {
            UsuarioAtual.validarAcesso(idUsuario, authentication);
        }
        return pratosService.listar(idRestaurante, null, null, null, null, idUsuario);
    }

    @PostMapping("/restaurantes/{idRestaurante}/pratos")
    @ResponseStatus(HttpStatus.CREATED)
    public PratoResponseDTO criar(@PathVariable Long idRestaurante,
                                  @Valid @RequestBody PratoRequestDTO dto) {
        return pratosService.criar(idRestaurante, dto);
    }

    @PutMapping("/pratos/{idPrato}")
    public PratoResponseDTO atualizar(@PathVariable Long idPrato,
                                      @Valid @RequestBody PratoRequestDTO dto) {
        return pratosService.atualizar(idPrato, dto);
    }

    @DeleteMapping("/pratos/{idPrato}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable Long idPrato) {
        pratosService.remover(idPrato);
    }

    @GetMapping("/pratos/{idPrato}/foto")
    public ResponseEntity<byte[]> buscarFoto(@PathVariable Long idPrato) {
        byte[] foto = pratosService.buscarFoto(idPrato);

        return ResponseEntity.ok()
                .contentType(ImagemUtil.tipoDaImagem(foto))
                .header(HttpHeaders.CACHE_CONTROL, "max-age=3600")
                .body(foto);
    }

    @PostMapping(value = "/pratos/{idPrato}/foto", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public PratoResponseDTO enviarFoto(@PathVariable Long idPrato,
                                       @RequestParam("arquivo") MultipartFile arquivo) {
        return pratosService.atualizarFoto(idPrato, arquivo);
    }
}
