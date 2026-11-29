package br.com.oullin.oullin_delivery.controller;

import br.com.oullin.oullin_delivery.DTO.request.ComentarioRequestDTO;
import br.com.oullin.oullin_delivery.DTO.response.ComentarioResponseDTO;
import br.com.oullin.oullin_delivery.security.UsuarioAtual;
import br.com.oullin.oullin_delivery.service.ComentarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ComentarioController {

    private final ComentarioService comentarioService;

    public ComentarioController(ComentarioService comentarioService) {
        this.comentarioService = comentarioService;
    }

    @PostMapping("/pedidos/{idPedido}/avaliacao")
    @ResponseStatus(HttpStatus.CREATED)
    public ComentarioResponseDTO avaliar(@PathVariable Long idPedido,
                                         @Valid @RequestBody ComentarioRequestDTO dto,
                                         Authentication authentication) {
        return comentarioService.avaliar(idPedido, UsuarioAtual.id(authentication), dto);
    }

    @GetMapping("/restaurantes/{idRestaurante}/avaliacoes")
    public List<ComentarioResponseDTO> listar(@PathVariable Long idRestaurante) {
        return comentarioService.listarDoRestaurante(idRestaurante);
    }
}
