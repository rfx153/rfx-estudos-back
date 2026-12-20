package rfx_estudos.dto;

import rfx_estudos.domain.Usuario;

public record UsuarioResponseDTO(
        Long id,
        String username,
        String nome,
        String role,
        boolean ativo) {

    public static UsuarioResponseDTO from(Usuario usuario) {
        return new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getUsername(),
                usuario.getNome(),
                usuario.getRole().name(),
                usuario.isAtivo());
    }
}
