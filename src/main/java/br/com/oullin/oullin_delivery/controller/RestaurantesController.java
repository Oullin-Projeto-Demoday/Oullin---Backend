package br.com.oullin.oullin_delivery.controller;

import br.com.oullin.oullin_delivery.DTO.RestaurantesDTO;
import br.com.oullin.oullin_delivery.DTO.request.AtualizarStatusRestauranteDTO;
import br.com.oullin.oullin_delivery.DTO.response.PaginaResponseDTO;
import br.com.oullin.oullin_delivery.DTO.response.RestauranteResponseDTO;
import br.com.oullin.oullin_delivery.DTO.response.RestauranteResumoDTO;
import br.com.oullin.oullin_delivery.service.RestaurantesService;
import br.com.oullin.oullin_delivery.security.UsuarioAtual;
import br.com.oullin.oullin_delivery.util.ImagemUtil;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class RestaurantesController {

    private final RestaurantesService restaurantesService;

    public RestaurantesController(RestaurantesService restaurantesService) {
        this.restaurantesService = restaurantesService;
    }

    @GetMapping("/restaurantes")
    public PaginaResponseDTO<RestauranteResumoDTO> listar(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long idUsuario,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "nomeFantasia") String sort,
            Authentication authentication) {

        if (idUsuario != null) {
            UsuarioAtual.validarAcesso(idUsuario, authentication);
        }

        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), 100),
                Sort.by(sort).ascending());

        return restaurantesService.listar(q, status, idUsuario, pageable);
    }

    @GetMapping("/restaurantes/{idRestaurante}")
    public RestauranteResponseDTO buscar(@PathVariable Long idRestaurante) {
        return restaurantesService.buscarPorId(idRestaurante);
    }

    @PostMapping("/restaurantes")
    @ResponseStatus(HttpStatus.CREATED)
    public RestauranteResponseDTO criar(@Valid @RequestBody RestaurantesDTO dto) {
        return restaurantesService.cadastrarRestaurantes(dto);
    }

    @PutMapping("/restaurantes/{idRestaurante}")
    public RestauranteResponseDTO atualizar(@PathVariable Long idRestaurante,
                                            @Valid @RequestBody RestaurantesDTO dto) {
        return restaurantesService.atualizar(idRestaurante, dto);
    }

    @PatchMapping("/restaurantes/{idRestaurante}/status")
    public RestauranteResponseDTO alterarStatus(@PathVariable Long idRestaurante,
                                                @Valid @RequestBody AtualizarStatusRestauranteDTO dto) {
        return restaurantesService.alterarStatus(idRestaurante, dto.getStatus());
    }

    @GetMapping("/restaurantes/{idRestaurante}/foto")
    public ResponseEntity<byte[]> buscarFoto(@PathVariable Long idRestaurante) {
        byte[] foto = restaurantesService.buscarFoto(idRestaurante);

        return ResponseEntity.ok()
                .contentType(ImagemUtil.tipoDaImagem(foto))
                .header(HttpHeaders.CACHE_CONTROL, "max-age=3600")
                .body(foto);
    }

    @PostMapping(value = "/restaurantes/{idRestaurante}/foto", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public RestauranteResponseDTO enviarFoto(@PathVariable Long idRestaurante,
                                             @RequestParam("arquivo") MultipartFile arquivo) {
        return restaurantesService.atualizarFoto(idRestaurante, arquivo);
    }
}
