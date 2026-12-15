package cl.duoc.msusuarios.config;

import cl.duoc.msusuarios.model.Usuario;
import cl.duoc.msusuarios.repository.UsuarioRepository;
import cl.duoc.msusuarios.service.UsuarioService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Al arrancar, crea las cuentas de prueba (datos ficticios) si la tabla está vacía.
 * Son las mismas cuentas demo que usa la app móvil.
 */
@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner cargarCuentasDemo(UsuarioRepository repository) {
        return args -> {
            if (repository.count() > 0) return;
            repository.save(new Usuario("Administrador ESFOCAR", "admin@esfocar.cl",
                    UsuarioService.hash("admin123"), "Administrador"));
            repository.save(new Usuario("Docente Demo", "docente@esfocar.cl",
                    UsuarioService.hash("demo123"), "Docente"));
            repository.save(new Usuario("Coordinadora Académica", "coordinador@esfocar.cl",
                    UsuarioService.hash("coord123"), "Coordinador"));
            repository.save(new Usuario("Instructor Demo", "instructor@esfocar.cl",
                    UsuarioService.hash("instr123"), "Instructor"));
        };
    }
}
