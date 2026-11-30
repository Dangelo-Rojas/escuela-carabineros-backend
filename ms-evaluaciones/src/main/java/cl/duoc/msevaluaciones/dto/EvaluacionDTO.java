package cl.duoc.msevaluaciones.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Datos de una evaluación que viajan como JSON entre la app y el microservicio.
 * Se usa para recibir (POST/PUT) y para devolver (GET). Al recibir, "id" se ignora.
 */
public record EvaluacionDTO(
        Long id,

        @NotBlank(message = "La rúbrica es obligatoria")
        @Size(max = 120)
        String rubrica,

        @NotBlank(message = "El correo del docente es obligatorio")
        String docenteCorreo,

        @NotBlank(message = "El evaluado es obligatorio")
        @Size(min = 2, max = 80, message = "El evaluado debe tener entre 2 y 80 caracteres")
        String evaluado,

        @NotBlank(message = "El tipo es obligatorio")
        @Pattern(regexp = "Individual|Grupal", message = "El tipo debe ser Individual o Grupal")
        String tipo,

        @NotBlank(message = "La sede es obligatoria")
        String sede,

        @NotNull(message = "La nota es obligatoria")
        @Min(value = 100, message = "La nota mínima es 1,00")
        @Max(value = 700, message = "La nota máxima es 7,00")
        Integer notaCentesimas,

        @NotNull(message = "El porcentaje de logro es obligatorio")
        @Min(0) @Max(100)
        Integer porcentajeLogro,

        String detalle,

        @Size(max = 500, message = "El comentario admite máximo 500 caracteres")
        String comentario,

        Double latitud,
        Double longitud,
        Long fecha
) {
}
