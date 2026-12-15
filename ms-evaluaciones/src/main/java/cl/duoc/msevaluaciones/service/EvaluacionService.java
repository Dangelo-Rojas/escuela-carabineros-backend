package cl.duoc.msevaluaciones.service;

import cl.duoc.msevaluaciones.dto.EvaluacionDTO;
import cl.duoc.msevaluaciones.exception.RecursoNoEncontradoException;
import cl.duoc.msevaluaciones.model.Evaluacion;
import cl.duoc.msevaluaciones.repository.EvaluacionRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/** Lógica de negocio de las evaluaciones (CRUD). */
@Service
public class EvaluacionService {

    private final EvaluacionRepository repository;

    public EvaluacionService(EvaluacionRepository repository) {
        this.repository = repository;
    }

    /** Lista todas, o solo las de un docente si viene su correo. Las más nuevas primero. */
    public List<EvaluacionDTO> listar(String docenteCorreo) {
        List<Evaluacion> lista = (docenteCorreo == null || docenteCorreo.isBlank())
                ? repository.findAllByOrderByFechaDesc()
                : repository.findByDocenteCorreoOrderByFechaDesc(docenteCorreo.trim().toLowerCase());
        return lista.stream().map(this::aDTO).toList();
    }

    public EvaluacionDTO buscarPorId(Long id) {
        return aDTO(obtener(id));
    }

    public EvaluacionDTO crear(EvaluacionDTO dto, UUID clave) {
        String envio = clave == null ? null : clave.toString();
        if (envio != null) {
            var anterior = repository.findByClaveEnvio(envio);
            if (anterior.isPresent()) return aDTO(anterior.get());
        }
        Evaluacion nueva = new Evaluacion();
        nueva.setClaveEnvio(envio);
        copiar(dto, nueva);
        nueva.setFecha(dto.fecha() != null ? dto.fecha() : System.currentTimeMillis());
        try {
            return aDTO(repository.save(nueva));
        } catch (DataIntegrityViolationException error) {
            // Dos reintentos simultáneos pueden haber consultado antes de la primera inserción.
            if (envio == null) throw error;
            return aDTO(repository.findByClaveEnvio(envio).orElseThrow(() -> error));
        }
    }

    public EvaluacionDTO actualizar(Long id, EvaluacionDTO dto) {
        Evaluacion actual = obtener(id);
        copiar(dto, actual); // la fecha original se mantiene
        return aDTO(repository.save(actual));
    }

    public void eliminar(Long id) {
        repository.delete(obtener(id));
    }

    // ---------------- Auxiliares ----------------

    private Evaluacion obtener(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe una evaluación con id " + id));
    }

    private void copiar(EvaluacionDTO dto, Evaluacion e) {
        e.setRubrica(dto.rubrica().trim());
        e.setDocenteCorreo(dto.docenteCorreo().trim().toLowerCase());
        e.setEvaluado(dto.evaluado().trim());
        e.setTipo(dto.tipo());
        e.setSede(dto.sede());
        e.setNotaCentesimas(dto.notaCentesimas());
        e.setPorcentajeLogro(dto.porcentajeLogro());
        e.setDetalle(dto.detalle());
        e.setComentario(dto.comentario() == null ? "" : dto.comentario().trim());
        e.setLatitud(dto.latitud());
        e.setLongitud(dto.longitud());
    }

    private EvaluacionDTO aDTO(Evaluacion e) {
        return new EvaluacionDTO(e.getId(), e.getRubrica(), e.getDocenteCorreo(), e.getEvaluado(),
                e.getTipo(), e.getSede(), e.getNotaCentesimas(), e.getPorcentajeLogro(), e.getDetalle(),
                e.getComentario(), e.getLatitud(), e.getLongitud(), e.getFecha());
    }
}
