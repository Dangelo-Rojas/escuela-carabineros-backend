package cl.duoc.msusuarios.dto;

/**
 * Lo que el microservicio DEVUELVE de un usuario.
 * No incluye la contraseña (ni su hash) por seguridad.
 */
public record UsuarioDTO(
        Long id,
        String nombre,
        String correo,
        String rol,
        boolean activo
) {
}
