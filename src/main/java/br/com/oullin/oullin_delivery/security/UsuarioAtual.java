package br.com.oullin.oullin_delivery.security;

import br.com.oullin.oullin_delivery.exception.AcessoNegadoException;
import br.com.oullin.oullin_delivery.exception.NaoAutenticadoException;
import org.springframework.security.core.Authentication;

public final class UsuarioAtual {

    private UsuarioAtual() {
    }

    public static Long id(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof UsuarioAutenticado usuario)) {
            throw new NaoAutenticadoException("É necessário estar autenticado para acessar este recurso");
        }
        return usuario.id();
    }

    public static void validarAcesso(Long idSolicitado, Authentication authentication) {
        if (!id(authentication).equals(idSolicitado)) {
            throw new AcessoNegadoException("Você só pode acessar os seus próprios dados");
        }
    }
}
