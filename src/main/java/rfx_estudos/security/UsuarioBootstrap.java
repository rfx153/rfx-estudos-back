package rfx_estudos.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import rfx_estudos.domain.Usuario;
import rfx_estudos.domain.UsuarioRole;
import rfx_estudos.repository.UsuarioRepository;

@Component
@ConditionalOnProperty(prefix = "app.auth", name = "enabled", havingValue = "true")
public class UsuarioBootstrap implements ApplicationRunner {

    private static final Logger logger = LoggerFactory.getLogger(UsuarioBootstrap.class);

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final String username;
    private final String password;
    private final String nome;

    public UsuarioBootstrap(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.auth.bootstrap.username:}") String username,
            @Value("${app.auth.bootstrap.password:}") String password,
            @Value("${app.auth.bootstrap.name:Administrador}") String nome) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.username = username;
        this.password = password;
        this.nome = nome;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (usuarioRepository.count() > 0) {
            return;
        }

        if (!StringUtils.hasText(username) || !StringUtils.hasText(password)) {
            throw new IllegalStateException(
                    "A tabela usuarios esta vazia; configure RFX_BOOTSTRAP_USERNAME e RFX_BOOTSTRAP_PASSWORD");
        }

        String nomeInicial = StringUtils.hasText(nome) ? nome.trim() : username.trim();
        Usuario administrador = Usuario.criar(
                username,
                passwordEncoder.encode(password),
                nomeInicial,
                UsuarioRole.ADMIN);
        usuarioRepository.save(administrador);
        logger.info("Usuario administrador inicial criado: {}", administrador.getUsername());
    }
}
