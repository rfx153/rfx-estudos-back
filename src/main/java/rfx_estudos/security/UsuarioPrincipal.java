package rfx_estudos.security;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import rfx_estudos.domain.Usuario;

public class UsuarioPrincipal implements UserDetails {

    private final Long id;
    private final String username;
    private final String nome;
    private final String password;
    private final boolean ativo;
    private final List<GrantedAuthority> authorities;

    private UsuarioPrincipal(Usuario usuario) {
        this.id = usuario.getId();
        this.username = usuario.getUsername();
        this.nome = usuario.getNome();
        this.password = usuario.getSenhaHash();
        this.ativo = usuario.isAtivo();
        this.authorities = List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getRole().name()));
    }

    public static UsuarioPrincipal from(Usuario usuario) {
        return new UsuarioPrincipal(usuario);
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return ativo;
    }
}
