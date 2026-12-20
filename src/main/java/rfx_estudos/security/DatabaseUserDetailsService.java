package rfx_estudos.security;

import java.time.Duration;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import rfx_estudos.repository.UsuarioRepository;

@Service
@ConditionalOnProperty(prefix = "app.auth", name = "enabled", havingValue = "true")
public class DatabaseUserDetailsService implements UserDetailsService {

    private static final long CACHE_TTL_NANOS = Duration.ofMinutes(5).toNanos();

    private final UsuarioRepository usuarioRepository;
    private final ConcurrentMap<String, CacheEntry> cache = new ConcurrentHashMap<>();

    public DatabaseUserDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        if (username == null || username.isBlank()) {
            throw new UsernameNotFoundException("Usuario nao encontrado");
        }

        String usernameNormalizado = username.trim().toLowerCase(Locale.ROOT);
        long agora = System.nanoTime();
        CacheEntry entrada = cache.get(usernameNormalizado);
        if (entrada != null && entrada.expiraEmNanos() > agora) {
            return entrada.usuario();
        }

        UserDetails usuario = usuarioRepository.findByUsernameIgnoreCase(usernameNormalizado)
                .map(UsuarioPrincipal::from)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario nao encontrado"));
        cache.put(usernameNormalizado, new CacheEntry(usuario, agora + CACHE_TTL_NANOS));
        return usuario;
    }

    private record CacheEntry(UserDetails usuario, long expiraEmNanos) {}
}
