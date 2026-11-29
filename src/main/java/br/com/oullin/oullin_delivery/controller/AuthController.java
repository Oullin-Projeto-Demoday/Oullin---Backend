package br.com.oullin.oullin_delivery.controller;

import br.com.oullin.oullin_delivery.DTO.UsuarioDTO;
import br.com.oullin.oullin_delivery.DTO.request.LoginDTO;
import br.com.oullin.oullin_delivery.DTO.response.TokenResponseDTO;
import br.com.oullin.oullin_delivery.DTO.response.UsuarioResponseDTO;
import br.com.oullin.oullin_delivery.security.UsuarioAtual;
import br.com.oullin.oullin_delivery.service.AuthService;
import br.com.oullin.oullin_delivery.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final UsuarioService usuarioService;

    public AuthController(AuthService authService, UsuarioService usuarioService) {
        this.authService = authService;
        this.usuarioService = usuarioService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public TokenResponseDTO registrar(@Valid @RequestBody UsuarioDTO dto) {
        return authService.registrar(dto);
    }

    @PostMapping("/login")
    public TokenResponseDTO login(@Valid @RequestBody LoginDTO dto) {
        return authService.login(dto);
    }

    @GetMapping("/me")
    public UsuarioResponseDTO me(Authentication authentication) {
        return usuarioService.buscarPorId(UsuarioAtual.id(authentication));
    }
}
