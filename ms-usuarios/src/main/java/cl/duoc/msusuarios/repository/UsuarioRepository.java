package cl.duoc.msusuarios.repository;

import cl.duoc.msusuarios.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Acceso a la tabla "usuarios". Al extender JpaRepository, Spring Data
 * ya trae findAll, findById, save, deleteById, etc. sin escribir SQL.
 * Los métodos de abajo los genera Spring a partir de su nombre.
 */
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByCorreo(String correo);

    boolean existsByCorreo(String correo);

    long countByRolAndActivoTrue(String rol);
}
