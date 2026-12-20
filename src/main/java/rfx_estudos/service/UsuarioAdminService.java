package rfx_estudos.service;

import java.util.List;
import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import rfx_estudos.domain.Usuario;
import rfx_estudos.domain.UsuarioRole;
import rfx_estudos.dto.UsuarioRequestDTO;
import rfx_estudos.dto.UsuarioResponseDTO;
import rfx_estudos.repository.UsuarioRepository;

@Service
public class UsuarioAdminService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioAdminService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponseDTO> listar() {
        return usuarioRepository.findAllByOrderByUsernameAsc().stream()
                .map(UsuarioResponseDTO::from)
                .toList();
    }

    @Transactional
    public UsuarioResponseDTO criar(UsuarioRequestDTO dados) {
        validar(dados);
        String username = dados.username().trim().toLowerCase(Locale.ROOT);
        if (usuarioRepository.existsByUsernameIgnoreCase(username)) {
            throw new UsuarioConflitoException("Username ja cadastrado");
        }

        Usuario usuario = Usuario.criar(
                username,
                passwordEncoder.encode(dados.password()),
                dados.nome().trim(),
                UsuarioRole.USER);
        try {
            return UsuarioResponseDTO.from(usuarioRepository.saveAndFlush(usuario));
        } catch (DataIntegrityViolationException exception) {
            throw new UsuarioConflitoException("Username ja cadastrado");
        }
    }

    private void validar(UsuarioRequestDTO dados) {
        if (dados == null
                || dados.username() == null || dados.username().isBlank()
                || dados.nome() == null || dados.nome().isBlank()
                || dados.password() == null || dados.password().length() < 8) {
            throw new UsuarioInvalidoException(
                    "Username e nome sao obrigatorios; a senha deve ter pelo menos 8 caracteres");
        }
        if (!dados.username().trim().matches("[A-Za-z0-9._-]{3,100}")) {
            throw new UsuarioInvalidoException(
                    "Username deve ter de 3 a 100 caracteres e usar apenas letras, numeros, ponto, hifen ou sublinhado");
        }
    }
}
