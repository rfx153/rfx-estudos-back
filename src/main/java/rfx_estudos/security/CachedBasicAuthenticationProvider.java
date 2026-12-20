package rfx_estudos.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.HexFormat;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.springframework.security.authentication.AccountExpiredException;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Evita repetir o BCrypt em cada requisição HTTP Basic feita pelo mesmo cliente.
 * A senha nunca é armazenada: a chave do cache é um hash com segredo aleatório,
 * válido somente enquanto este processo estiver em execução.
 */
public class CachedBasicAuthenticationProvider implements AuthenticationProvider {

    private static final long CACHE_TTL_NANOS = Duration.ofMinutes(5).toNanos();
    private static final int CACHE_MAX_ENTRIES = 1_000;

    private final UserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final byte[] cacheSecret = new byte[32];
    private final ConcurrentMap<String, CacheEntry> cache = new ConcurrentHashMap<>();

    public CachedBasicAuthenticationProvider(
            UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {
        this.userDetailsService = userDetailsService;
        this.passwordEncoder = passwordEncoder;
        new SecureRandom().nextBytes(cacheSecret);
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String username = authentication.getName();
        String password = authentication.getCredentials() == null
                ? null
                : authentication.getCredentials().toString();
        if (username == null || username.isBlank() || password == null) {
            throw new BadCredentialsException("Credenciais invalidas");
        }

        String cacheKey = cacheKey(username, password);
        long now = System.nanoTime();
        CacheEntry entry = cache.get(cacheKey);
        if (entry != null && entry.expiresAtNanos() > now) {
            return authenticated(entry.user(), authentication);
        }
        if (entry != null) cache.remove(cacheKey, entry);

        UserDetails user = userDetailsService.loadUserByUsername(username);
        validateAccount(user);
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BadCredentialsException("Credenciais invalidas");
        }

        limitCache(now);
        cache.put(cacheKey, new CacheEntry(user, now + CACHE_TTL_NANOS));
        return authenticated(user, authentication);
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }

    private Authentication authenticated(UserDetails user, Authentication request) {
        var result = UsernamePasswordAuthenticationToken.authenticated(
                user, null, user.getAuthorities());
        result.setDetails(request.getDetails());
        return result;
    }

    private void validateAccount(UserDetails user) {
        if (!user.isAccountNonLocked()) throw new LockedException("Usuario bloqueado");
        if (!user.isEnabled()) throw new DisabledException("Usuario desativado");
        if (!user.isAccountNonExpired()) throw new AccountExpiredException("Usuario expirado");
        if (!user.isCredentialsNonExpired()) throw new CredentialsExpiredException("Credencial expirada");
    }

    private String cacheKey(String username, String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(cacheSecret);
            digest.update(username.trim().toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8));
            digest.update((byte) 0);
            digest.update(password.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest.digest());
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 indisponivel", exception);
        }
    }

    private void limitCache(long now) {
        if (cache.size() < CACHE_MAX_ENTRIES) return;
        cache.entrySet().removeIf(entry -> entry.getValue().expiresAtNanos() <= now);
        if (cache.size() >= CACHE_MAX_ENTRIES) cache.clear();
    }

    private record CacheEntry(UserDetails user, long expiresAtNanos) {}
}
