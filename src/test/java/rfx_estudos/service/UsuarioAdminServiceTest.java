package rfx_estudos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import rfx_estudos.domain.Usuario;
import rfx_estudos.domain.UsuarioRole;
import rfx_estudos.dto.UsuarioRequestDTO;
import rfx_estudos.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class UsuarioAdminServiceTest {

    @Mock private UsuarioRepository usuarioRepository;
    @Mock private PasswordEncoder passwordEncoder;

    @InjectMocks private UsuarioAdminService service;

    @Test
    void deveCriarSegundoUsuarioComSenhaCriptografadaEPapelUser() {
        when(usuarioRepository.existsByUsernameIgnoreCase("maria")).thenReturn(false);
        when(passwordEncoder.encode("senha-forte")).thenReturn("hash-bcrypt");
        when(usuarioRepository.saveAndFlush(any(Usuario.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        var resposta = service.criar(new UsuarioRequestDTO(
                "Maria", "Maria da Silva", "senha-forte"));

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).saveAndFlush(captor.capture());
        assertThat(captor.getValue().getUsername()).isEqualTo("maria");
        assertThat(captor.getValue().getSenhaHash()).isEqualTo("hash-bcrypt");
        assertThat(captor.getValue().getRole()).isEqualTo(UsuarioRole.USER);
        assertThat(resposta.username()).isEqualTo("maria");
    }

    @Test
    void deveRecusarUsernameDuplicadoIgnorandoMaiusculas() {
        when(usuarioRepository.existsByUsernameIgnoreCase("maria")).thenReturn(true);

        assertThatThrownBy(() -> service.criar(new UsuarioRequestDTO(
                "Maria", "Outra Maria", "senha-forte")))
                .isInstanceOf(UsuarioConflitoException.class);

        verify(usuarioRepository, never()).saveAndFlush(any());
    }

    @Test
    void deveExigirSenhaComPeloMenosOitoCaracteres() {
        assertThatThrownBy(() -> service.criar(new UsuarioRequestDTO(
                "maria", "Maria", "curta")))
                .isInstanceOf(UsuarioInvalidoException.class);

        verify(usuarioRepository, never()).saveAndFlush(any());
    }
}
