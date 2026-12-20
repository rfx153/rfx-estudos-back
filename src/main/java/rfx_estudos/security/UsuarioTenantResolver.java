package rfx_estudos.security;

import java.util.Map;

import org.hibernate.cfg.AvailableSettings;
import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.springframework.boot.hibernate.autoconfigure.HibernatePropertiesCustomizer;
import org.springframework.stereotype.Component;

@Component
public class UsuarioTenantResolver
        implements CurrentTenantIdentifierResolver<Long>, HibernatePropertiesCustomizer {

    static final Long SEM_USUARIO = -1L;

    private final UsuarioAtual usuarioAtual;

    public UsuarioTenantResolver(UsuarioAtual usuarioAtual) {
        this.usuarioAtual = usuarioAtual;
    }

    @Override
    public Long resolveCurrentTenantIdentifier() {
        return usuarioAtual.principal()
                .map(UsuarioPrincipal::getId)
                .orElse(SEM_USUARIO);
    }

    @Override
    public boolean validateExistingCurrentSessions() {
        return true;
    }

    @Override
    public void customize(Map<String, Object> hibernateProperties) {
        hibernateProperties.put(AvailableSettings.MULTI_TENANT_IDENTIFIER_RESOLVER, this);
    }
}
