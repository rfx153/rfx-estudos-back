package rfx_estudos.security;

import java.util.Optional;

import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class UsuarioAtual {

    public Long id() {
        return principal()
                .map(UsuarioPrincipal::getId)
                .orElseThrow(() -> new AuthenticationCredentialsNotFoundException(
                        "Usuario autenticado nao encontrado"));
    }

    public Optional<UsuarioPrincipal> principal() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return Optional.empty();
        }
        if (authentication.getPrincipal() instanceof UsuarioPrincipal usuarioPrincipal) {
            return Optional.of(usuarioPrincipal);
        }
        return Optional.empty();
    }
}
