package cl.duoc.msusuarios.service;

import cl.duoc.msusuarios.dto.LoginRequest;
import cl.duoc.msusuarios.dto.UsuarioRequest;
import cl.duoc.msusuarios.exception.RecursoNoEncontradoException;
import cl.duoc.msusuarios.exception.ReglaNegocioException;
import cl.duoc.msusuarios.model.Usuario;
import cl.duoc.msusuarios.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {
    @Mock UsuarioRepository repository;
    @InjectMocks UsuarioService service;

    private Usuario admin;

    @BeforeEach
    void preparar() {
        admin = new Usuario("Ana Soto", "admin@esfocar.cl", UsuarioService.hash("abc123"), "Administrador");
        admin.setId(1L);
    }

    @Test
    void crearConCorreoRepetidoLanzaError() {
        when(repository.existsByCorreo("admin@esfocar.cl")).thenReturn(true);
        var request = new UsuarioRequest("Ana Soto", " ADMIN@ESFOCAR.CL ", "abc123", "Docente", true);
        assertThrows(ReglaNegocioException.class, () -> service.crear(request));
        verify(repository, never()).save(any());
    }

    @Test
    void crearConPasswordSinNumerosEsRechazado() {
        var request = new UsuarioRequest("Ana Soto", "ana@esfocar.cl", "abcdef", "Docente", true);
        assertThrows(ReglaNegocioException.class, () -> service.crear(request));
        verify(repository, never()).save(any());
    }

    @Test
    void crearGuardaHashYNormalizaCorreo() {
        when(repository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));
        var request = new UsuarioRequest(" Ana Soto ", " ANA@ESFOCAR.CL ", "abc123", "Docente", true);
        service.crear(request);
        var captor = org.mockito.ArgumentCaptor.forClass(Usuario.class);
        verify(repository).save(captor.capture());
        assertEquals("ana@esfocar.cl", captor.getValue().getCorreo());
        assertEquals(UsuarioService.hash("abc123"), captor.getValue().getPasswordHash());
        assertNotEquals("abc123", captor.getValue().getPasswordHash());
    }

    @Test
    void loginRechazaPasswordIncorrecto() {
        when(repository.findByCorreo("admin@esfocar.cl")).thenReturn(Optional.of(admin));
        assertThrows(ReglaNegocioException.class,
                () -> service.login(new LoginRequest("admin@esfocar.cl", "incorrecta")));
    }

    @Test
    void loginRechazaCuentaInactiva() {
        admin.setActivo(false);
        when(repository.findByCorreo("admin@esfocar.cl")).thenReturn(Optional.of(admin));
        assertThrows(ReglaNegocioException.class,
                () -> service.login(new LoginRequest("admin@esfocar.cl", "abc123")));
    }

    @Test
    void noPermiteEliminarUltimoAdministradorActivo() {
        when(repository.findById(1L)).thenReturn(Optional.of(admin));
        when(repository.countByRolAndActivoTrue(UsuarioService.ADMIN)).thenReturn(1L);
        assertThrows(ReglaNegocioException.class, () -> service.eliminar(1L));
        verify(repository, never()).delete(any());
    }

    @Test
    void noPermiteDesactivarUltimoAdministradorActivo() {
        when(repository.findById(1L)).thenReturn(Optional.of(admin));
        when(repository.findByCorreo("admin@esfocar.cl")).thenReturn(Optional.of(admin));
        when(repository.countByRolAndActivoTrue(UsuarioService.ADMIN)).thenReturn(1L);
        var request = new UsuarioRequest("Ana Soto", "admin@esfocar.cl", "", "Administrador", false);
        assertThrows(ReglaNegocioException.class, () -> service.actualizar(1L, request));
        verify(repository, never()).save(any());
    }

    @Test
    void buscarIdInexistenteDa404() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RecursoNoEncontradoException.class, () -> service.buscarPorId(99L));
    }
}
