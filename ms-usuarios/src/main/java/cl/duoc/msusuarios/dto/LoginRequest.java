package cl.duoc.msusuarios.dto;

import jakarta.validation.constraints.NotBlank;

/** Datos para iniciar sesión contra el microservicio. */
public record LoginRequest(
        @NotBlank(message = "El correo es obligatorio") String correo,
        @NotBlank(message = "La contraseña es obligatoria") String password
) {
}
