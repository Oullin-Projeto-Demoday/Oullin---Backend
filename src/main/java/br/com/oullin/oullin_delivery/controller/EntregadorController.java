package br.com.oullin.oullin_delivery.controller;

import br.com.oullin.oullin_delivery.DTO.request.EntregadorRequestDTO;
import br.com.oullin.oullin_delivery.DTO.response.EntregadorResponseDTO;
import br.com.oullin.oullin_delivery.service.EntregadorService;
import br.com.oullin.oullin_delivery.util.ImagemUtil;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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
@RequestMapping("/entregadores")
public class EntregadorController {

    private final EntregadorService entregadorService;

    public EntregadorController(EntregadorService entregadorService) {
        this.entregadorService = entregadorService;
    }

    @GetMapping
    public List<EntregadorResponseDTO> listar(
            @RequestParam(required = false) String nome,
            @RequestParam(defaultValue = "false") boolean apenasAtivos) {
        return entregadorService.listar(nome, apenasAtivos);
    }

    @GetMapping("/{idEntregador}")
    public EntregadorResponseDTO buscar(@PathVariable Long idEntregador) {
        return entregadorService.buscarPorId(idEntregador);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EntregadorResponseDTO criar(@Valid @RequestBody EntregadorRequestDTO dto) {
        return entregadorService.criar(dto);
    }

    @PutMapping("/{idEntregador}")
    public EntregadorResponseDTO atualizar(@PathVariable Long idEntregador,
                                           @Valid @RequestBody EntregadorRequestDTO dto) {
        return entregadorService.atualizar(idEntregador, dto);
    }

    @GetMapping("/{idEntregador}/foto")
    public ResponseEntity<byte[]> buscarFoto(@PathVariable Long idEntregador) {
        byte[] foto = entregadorService.buscarFoto(idEntregador);

        return ResponseEntity.ok()
                .contentType(ImagemUtil.tipoDaImagem(foto))
                .header(HttpHeaders.CACHE_CONTROL, "max-age=3600")
                .body(foto);
    }

    @PostMapping(value = "/{idEntregador}/foto", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public EntregadorResponseDTO enviarFoto(@PathVariable Long idEntregador,
                                            @RequestParam("arquivo") MultipartFile arquivo) {
        return entregadorService.atualizarFoto(idEntregador, arquivo);
    }
}
