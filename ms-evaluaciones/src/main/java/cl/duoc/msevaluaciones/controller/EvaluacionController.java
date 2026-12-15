package cl.duoc.msevaluaciones.controller;

import cl.duoc.msevaluaciones.dto.EvaluacionDTO;
import cl.duoc.msevaluaciones.service.EvaluacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Endpoints REST de evaluaciones. Base: http://localhost:8082/api/v1/evaluaciones
 * (desde el emulador Android: http://10.0.2.2:8082/api/v1/evaluaciones)
 */
@RestController
@RequestMapping("/api/v1/evaluaciones")
@Tag(name = "Evaluaciones", description = "Evaluaciones aplicadas en terreno con rúbricas")
public class EvaluacionController {

    private final EvaluacionService service;

    public EvaluacionController(EvaluacionService service) {
        this.service = service;
    }

    @Operation(summary = "Listar evaluaciones (opcional: ?docente=correo)")
    @GetMapping
    public List<EvaluacionDTO> listar(@RequestParam(name = "docente", required = false) String docente) {
        return service.listar(docente);
    }

    @Operation(summary = "Buscar una evaluación por id")
    @GetMapping("/{id}")
    public EvaluacionDTO buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @Operation(summary = "Registrar una evaluación")
    @PostMapping
    public ResponseEntity<EvaluacionDTO> crear(
            @Valid @RequestBody EvaluacionDTO dto,
            @RequestHeader(name = "Idempotency-Key", required = false) UUID clave) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(dto, clave));
    }

    @Operation(summary = "Actualizar una evaluación")
    @PutMapping("/{id}")
    public EvaluacionDTO actualizar(@PathVariable Long id, @Valid @RequestBody EvaluacionDTO dto) {
        return service.actualizar(id, dto);
    }

    @Operation(summary = "Eliminar una evaluación")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
