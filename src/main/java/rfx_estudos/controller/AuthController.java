package rfx_estudos.controller;

import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import rfx_estudos.security.UsuarioPrincipal;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "${app.frontend.url}")
@ConditionalOnProperty(prefix = "app.auth", name = "enabled", havingValue = "true")
public class AuthController {

    @GetMapping("/session")
    public Map<String, String> session(Authentication authentication) {
        String nome = authentication.getPrincipal() instanceof UsuarioPrincipal usuario
                ? usuario.getNome()
                : authentication.getName();
        String role = authentication.getAuthorities().stream()
                .map(authority -> authority.getAuthority())
                .filter(authority -> authority.startsWith("ROLE_"))
                .map(authority -> authority.substring("ROLE_".length()))
                .findFirst()
                .orElse("USER");
        return Map.of(
                "username", authentication.getName(),
                "nome", nome,
                "role", role);
    }
}
