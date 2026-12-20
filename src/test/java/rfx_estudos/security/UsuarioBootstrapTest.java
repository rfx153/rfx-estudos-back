package rfx_estudos.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import rfx_estudos.domain.Usuario;
import rfx_estudos.domain.UsuarioRole;
import rfx_estudos.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class UsuarioBootstrapTest {

    @Mock private UsuarioRepository usuarioRepository;
    @Mock private PasswordEncoder passwordEncoder;

    @Test
    void deveCriarPrimeiroUsuarioComoAdministrador() {
        when(usuarioRepository.count()).thenReturn(0L);
        when(passwordEncoder.encode("senha-forte")).thenReturn("hash-bcrypt");
        UsuarioBootstrap bootstrap = new UsuarioBootstrap(
                usuarioRepository, passwordEncoder, " Rafael ", "senha-forte", "Rafael");

        bootstrap.run(null);

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture());
        Usuario criado = captor.getValue();
        assertThat(criado.getUsername()).isEqualTo("rafael");
        assertThat(criado.getSenhaHash()).isEqualTo("hash-bcrypt");
        assertThat(criado.getNome()).isEqualTo("Rafael");
        assertThat(criado.getRole()).isEqualTo(UsuarioRole.ADMIN);
        assertThat(criado.isAtivo()).isTrue();
    }

    @Test
    void naoDeveAlterarUsuarioExistente() {
        when(usuarioRepository.count()).thenReturn(1L);
        UsuarioBootstrap bootstrap = new UsuarioBootstrap(
                usuarioRepository, passwordEncoder, "rafael", "nova-senha", "Rafael");

        bootstrap.run(null);

        verify(passwordEncoder, never()).encode(any());
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void deveFalharClaramenteQuandoBancoEstaVazioESegredoNaoFoiConfigurado() {
        when(usuarioRepository.count()).thenReturn(0L);
        UsuarioBootstrap bootstrap = new UsuarioBootstrap(
                usuarioRepository, passwordEncoder, "", "", "Administrador");

        assertThatThrownBy(() -> bootstrap.run(null))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("RFX_BOOTSTRAP_USERNAME")
                .hasMessageContaining("RFX_BOOTSTRAP_PASSWORD");
    }
}
