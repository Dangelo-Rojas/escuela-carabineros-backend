package cl.duoc.msusuarios.service;

import cl.duoc.msusuarios.dto.LoginRequest;
import cl.duoc.msusuarios.dto.UsuarioDTO;
import cl.duoc.msusuarios.dto.UsuarioRequest;
import cl.duoc.msusuarios.exception.RecursoNoEncontradoException;
import cl.duoc.msusuarios.exception.ReglaNegocioException;
import cl.duoc.msusuarios.model.Usuario;
import cl.duoc.msusuarios.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;

/**
 * Lógica de negocio de las cuentas: crear, listar, editar, eliminar y login.
 * El controlador solo recibe la petición; las reglas viven aquí.
 */
@Service
public class UsuarioService {

    public static final String ADMIN = "Administrador";

    private final UsuarioRepository repository;

    // Inyección por constructor: Spring entrega el repositorio
    public UsuarioService(UsuarioRepository repository) {
        this.repository = repository;
    }

    public List<UsuarioDTO> listar() {
        return repository.findAll().stream().map(this::aDTO).toList();
    }

    public UsuarioDTO buscarPorId(Long id) {
        return aDTO(obtener(id));
    }

    public UsuarioDTO crear(UsuarioRequest req) {
        String correo = req.correo().trim().toLowerCase();
        if (repository.existsByCorreo(correo)) {
            throw new ReglaNegocioException("Ya existe una cuenta con ese correo");
        }
        validarPassword(req.password());
        Usuario nuevo = new Usuario(req.nombre().trim(), correo, hash(req.password()), req.rol());
        if (req.activo() != null) nuevo.setActivo(req.activo());
        return aDTO(repository.save(nuevo));
    }

    public UsuarioDTO actualizar(Long id, UsuarioRequest req) {
        Usuario actual = obtener(id);
        String correo = req.correo().trim().toLowerCase();

        repository.findByCorreo(correo)
                .filter(otro -> !otro.getId().equals(id))
                .ifPresent(otro -> { throw new ReglaNegocioException("Ya existe otra cuenta con ese correo"); });

        boolean nuevoActivo = req.activo() != null ? req.activo() : actual.isActivo();
        verificarQueQuedeUnAdmin(actual, req.rol(), nuevoActivo);

        actual.setNombre(req.nombre().trim());
        actual.setCorreo(correo);
        actual.setRol(req.rol());
        actual.setActivo(nuevoActivo);
        // Contraseña vacía = se mantiene la actual
        if (req.password() != null && !req.password().isBlank()) {
            validarPassword(req.password());
            actual.setPasswordHash(hash(req.password()));
        }
        return aDTO(repository.save(actual));
    }

    public void eliminar(Long id) {
        Usuario actual = obtener(id);
        verificarQueQuedeUnAdmin(actual, "Docente", false);
        repository.delete(actual);
    }

    /** Verifica correo + contraseña y que la cuenta esté activa. */
    public UsuarioDTO login(LoginRequest req) {
        Usuario usuario = repository.findByCorreo(req.correo().trim().toLowerCase())
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe una cuenta con ese correo"));
        if (!usuario.getPasswordHash().equals(hash(req.password()))) {
            throw new ReglaNegocioException("Contraseña incorrecta");
        }
        if (!usuario.isActivo()) {
            throw new ReglaNegocioException("La cuenta está desactivada. Contacta al administrador.");
        }
        return aDTO(usuario);
    }

    // ---------------- Reglas internas ----------------

    private Usuario obtener(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un usuario con id " + id));
    }

    private void validarPassword(String password) {
        if (password == null || password.length() < 6
                || password.chars().noneMatch(Character::isDigit)
                || password.chars().noneMatch(Character::isLetter)) {
            throw new ReglaNegocioException("La contraseña debe tener 6+ caracteres, con letras y números");
        }
    }

    /** Regla de negocio: siempre debe quedar al menos un administrador activo. */
    private void verificarQueQuedeUnAdmin(Usuario actual, String nuevoRol, boolean nuevoActivo) {
        boolean eraAdminActivo = ADMIN.equals(actual.getRol()) && actual.isActivo();
        boolean seguiraAdminActivo = ADMIN.equals(nuevoRol) && nuevoActivo;
        if (eraAdminActivo && !seguiraAdminActivo && repository.countByRolAndActivoTrue(ADMIN) <= 1) {
            throw new ReglaNegocioException("Debe quedar al menos un administrador activo");
        }
    }

    /** SHA-256 en hexadecimal, igual que la app móvil (utils/Seguridad.kt). */
    public static String hash(String texto) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(texto.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private UsuarioDTO aDTO(Usuario u) {
        return new UsuarioDTO(u.getId(), u.getNombre(), u.getCorreo(), u.getRol(), u.isActivo());
    }
}
