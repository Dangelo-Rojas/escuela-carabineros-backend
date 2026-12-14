package cl.duoc.msusuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Lo que el microservicio RECIBE para crear o editar un usuario.
 * Las anotaciones validan los datos antes de llegar al servicio:
 * si algo no cumple, responde 400 Bad Request con el mensaje.
 */
public record UsuarioRequest(

        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres")
        String nombre,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato válido")
        String correo,

        // Obligatoria al crear; al editar puede venir vacía para mantener la actual
        @Size(max = 100, message = "La contraseña es demasiado larga")
        String password,

        @NotBlank(message = "El rol es obligatorio")
        @Pattern(regexp = "Instructor|Docente|Coordinador|Administrador",
                message = "El rol debe ser Instructor, Docente, Coordinador o Administrador")
        String rol,

        Boolean activo
) {
}
