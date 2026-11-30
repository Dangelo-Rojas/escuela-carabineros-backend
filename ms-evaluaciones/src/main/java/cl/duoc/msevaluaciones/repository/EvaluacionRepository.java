package cl.duoc.msevaluaciones.repository;

import cl.duoc.msevaluaciones.model.Evaluacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Acceso a la tabla "evaluaciones". Spring Data genera el SQL de cada método. */
@Repository
public interface EvaluacionRepository extends JpaRepository<Evaluacion, Long> {

    List<Evaluacion> findAllByOrderByFechaDesc();

    List<Evaluacion> findByDocenteCorreoOrderByFechaDesc(String docenteCorreo);
}
