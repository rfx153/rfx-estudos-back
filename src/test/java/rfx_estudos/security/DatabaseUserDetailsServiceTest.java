package rfx_estudos.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import rfx_estudos.domain.Usuario;
import rfx_estudos.domain.UsuarioRole;
import rfx_estudos.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class DatabaseUserDetailsServiceTest {

    @Mock private UsuarioRepository usuarioRepository;

    @InjectMocks private DatabaseUserDetailsService service;

    @Test
    void deveCarregarUsuarioDoBancoIgnorandoMaiusculas() {
        Usuario usuario = Usuario.criar("rafael", "$2a$10$hash", "Rafael", UsuarioRole.ADMIN);
        when(usuarioRepository.findByUsernameIgnoreCase("rafael")).thenReturn(Optional.of(usuario));

        var detalhes = (UsuarioPrincipal) service.loadUserByUsername("  RAFAEL  ");

        assertThat(detalhes.getUsername()).isEqualTo("rafael");
        assertThat(detalhes.getNome()).isEqualTo("Rafael");
        assertThat(detalhes.getPassword()).isEqualTo("$2a$10$hash");
        assertThat(detalhes.getAuthorities())
                .extracting("authority")
                .containsExactly("ROLE_ADMIN");
        verify(usuarioRepository).findByUsernameIgnoreCase("rafael");
    }

    @Test
    void deveReutilizarUsuarioEmCacheDuranteAutenticacoesSeguidas() {
        Usuario usuario = Usuario.criar("rafael", "$2a$10$hash", "Rafael", UsuarioRole.ADMIN);
        when(usuarioRepository.findByUsernameIgnoreCase("rafael")).thenReturn(Optional.of(usuario));

        service.loadUserByUsername("Rafael");
        service.loadUserByUsername("  RAFAEL  ");

        verify(usuarioRepository, times(1)).findByUsernameIgnoreCase("rafael");
    }

    @Test
    void deveRecusarUsuarioInexistente() {
        when(usuarioRepository.findByUsernameIgnoreCase("inexistente")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.loadUserByUsername("inexistente"))
                .isInstanceOf(UsernameNotFoundException.class);
    }
}
