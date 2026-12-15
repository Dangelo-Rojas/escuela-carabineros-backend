package cl.duoc.msevaluaciones.service;

import cl.duoc.msevaluaciones.dto.EvaluacionDTO;
import cl.duoc.msevaluaciones.exception.RecursoNoEncontradoException;
import cl.duoc.msevaluaciones.model.Evaluacion;
import cl.duoc.msevaluaciones.repository.EvaluacionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EvaluacionServiceTest {
    @Mock EvaluacionRepository repository;
    @InjectMocks EvaluacionService service;

    private EvaluacionDTO datos(Long fecha) {
        return new EvaluacionDTO(null, "Rúbrica", " Docente@ESFOCAR.CL ", " Alumno Uno ",
                "Individual", "Santiago", 550, 75, "detalle", " comentario ", null, null, fecha);
    }

    @Test
    void crearSinFechaUsaFechaActual() {
        when(repository.save(any(Evaluacion.class))).thenAnswer(invocation -> invocation.getArgument(0));
        long antes = System.currentTimeMillis();
        var resultado = service.crear(datos(null), null);
        long despues = System.currentTimeMillis();
        assertTrue(resultado.fecha() >= antes && resultado.fecha() <= despues);
        assertEquals("docente@esfocar.cl", resultado.docenteCorreo());
    }

    @Test
    void reintentarDevuelveLaEvaluacionExistente() {
        var clave = UUID.randomUUID();
        var anterior = new Evaluacion();
        anterior.setId(12L);
        when(repository.findByClaveEnvio(clave.toString())).thenReturn(Optional.of(anterior));
        assertEquals(12L, service.crear(datos(100L), clave).id());
        verify(repository, never()).save(any());
    }

    @Test
    void reintentosSimultaneosRecuperanLaMismaFila() {
        var clave = UUID.randomUUID();
        var anterior = new Evaluacion();
        anterior.setId(13L);
        when(repository.findByClaveEnvio(clave.toString())).thenReturn(Optional.empty()).thenReturn(Optional.of(anterior));
        when(repository.save(any())).thenThrow(new DataIntegrityViolationException("clave duplicada"));
        assertEquals(13L, service.crear(datos(100L), clave).id());
    }

    @Test
    void actualizarConservaFechaOriginal() {
        var actual = new Evaluacion();
        actual.setId(7L);
        actual.setFecha(1000L);
        when(repository.findById(7L)).thenReturn(Optional.of(actual));
        when(repository.save(actual)).thenReturn(actual);
        var resultado = service.actualizar(7L, datos(9000L));
        assertEquals(1000L, resultado.fecha());
        assertEquals("Alumno Uno", resultado.evaluado());
    }

    @Test
    void eliminarIdInexistenteDa404() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RecursoNoEncontradoException.class, () -> service.eliminar(99L));
        verify(repository, never()).delete(any());
    }

    @Test
    void listarFiltraPorCorreoNormalizado() {
        when(repository.findByDocenteCorreoOrderByFechaDesc("docente@esfocar.cl"))
                .thenReturn(List.of());
        assertTrue(service.listar(" Docente@ESFOCAR.CL ").isEmpty());
        verify(repository).findByDocenteCorreoOrderByFechaDesc("docente@esfocar.cl");
        verify(repository, never()).findAllByOrderByFechaDesc();
    }
}
