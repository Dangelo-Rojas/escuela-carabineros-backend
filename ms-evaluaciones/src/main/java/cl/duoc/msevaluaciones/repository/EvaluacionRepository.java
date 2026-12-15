package cl.duoc.msevaluaciones.repository;

import cl.duoc.msevaluaciones.model.Evaluacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/** Acceso a la tabla "evaluaciones". Spring Data genera el SQL de cada método. */
@Repository
public interface EvaluacionRepository extends JpaRepository<Evaluacion, Long> {

    Optional<Evaluacion> findByClaveEnvio(String claveEnvio);

    List<Evaluacion> findAllByOrderByFechaDesc();

    List<Evaluacion> findByDocenteCorreoOrderByFechaDesc(String docenteCorreo);
}
