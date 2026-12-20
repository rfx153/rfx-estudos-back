package rfx_estudos.domain;

import org.hibernate.annotations.TenantId;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;

@MappedSuperclass
public abstract class EntidadeDoUsuario {

    @TenantId
    @Column(name = "usuario_fk", nullable = false, updatable = false)
    private Long usuarioId;

    public Long getUsuarioId() {
        return usuarioId;
    }
}
