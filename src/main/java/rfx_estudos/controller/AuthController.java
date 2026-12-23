package rfx_estudos.controller;

import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import rfx_estudos.security.UsuarioPrincipal;

@RestController
@RequestMapping("/api/auth")
@ConditionalOnProperty(prefix = "app.auth", name = "enabled", havingValue = "true")
public class AuthController {

    private final SecurityContextRepository securityContextRepository;

    public AuthController(SecurityContextRepository securityContextRepository) {
        this.securityContextRepository = securityContextRepository;
    }

    @PostMapping("/login")
    public Map<String, String> login(
            Authentication authentication,
            CsrfToken csrfToken,
            HttpServletRequest request,
            HttpServletResponse response) {
        securityContextRepository.saveContext(
                SecurityContextHolder.getContext(), request, response);
        return dadosSessao(authentication, csrfToken);
    }

    @GetMapping("/session")
    public Map<String, String> session(Authentication authentication, CsrfToken csrfToken) {
        return dadosSessao(authentication, csrfToken);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            Authentication authentication,
            HttpServletRequest request,
            HttpServletResponse response) {
        new SecurityContextLogoutHandler().logout(request, response, authentication);
        return ResponseEntity.noContent().build();
    }

    private Map<String, String> dadosSessao(
            Authentication authentication,
            CsrfToken csrfToken) {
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
                "role", role,
                "csrfToken", csrfToken.getToken());
    }
}
