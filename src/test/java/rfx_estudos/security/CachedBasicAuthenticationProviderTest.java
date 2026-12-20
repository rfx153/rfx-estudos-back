package rfx_estudos.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class CachedBasicAuthenticationProviderTest {

    @Mock private UserDetailsService userDetailsService;
    @Mock private PasswordEncoder passwordEncoder;

    private CachedBasicAuthenticationProvider provider;

    @BeforeEach
    void setUp() {
        provider = new CachedBasicAuthenticationProvider(userDetailsService, passwordEncoder);
    }

    @Test
    void deveReutilizarCredencialJaValidadaSemRepetirBcrypt() {
        var user = User.withUsername("rafael").password("hash-bcrypt").roles("ADMIN").build();
        when(userDetailsService.loadUserByUsername("rafael")).thenReturn(user);
        when(passwordEncoder.matches("senha", "hash-bcrypt")).thenReturn(true);

        var first = provider.authenticate(token("rafael", "senha"));
        var second = provider.authenticate(token("rafael", "senha"));

        assertThat(first.isAuthenticated()).isTrue();
        assertThat(second.isAuthenticated()).isTrue();
        verify(userDetailsService, times(1)).loadUserByUsername("rafael");
        verify(passwordEncoder, times(1)).matches("senha", "hash-bcrypt");
    }

    @Test
    void naoDeveGuardarSenhaIncorretaNoCache() {
        var user = User.withUsername("rafael").password("hash-bcrypt").roles("ADMIN").build();
        when(userDetailsService.loadUserByUsername("rafael")).thenReturn(user);
        when(passwordEncoder.matches("errada", "hash-bcrypt")).thenReturn(false);

        assertThatThrownBy(() -> provider.authenticate(token("rafael", "errada")))
                .isInstanceOf(BadCredentialsException.class);
        assertThatThrownBy(() -> provider.authenticate(token("rafael", "errada")))
                .isInstanceOf(BadCredentialsException.class);

        verify(passwordEncoder, times(2)).matches("errada", "hash-bcrypt");
    }

    private UsernamePasswordAuthenticationToken token(String username, String password) {
        return UsernamePasswordAuthenticationToken.unauthenticated(username, password);
    }
}
