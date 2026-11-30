package cl.duoc.msusuarios.exception;

/** Se lanza cuando la operación viola una regla de negocio (responde 409 Conflict). */
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
