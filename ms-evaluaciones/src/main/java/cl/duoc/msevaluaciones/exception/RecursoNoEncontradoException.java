package cl.duoc.msevaluaciones.exception;

/** Se lanza cuando se busca un registro por id y no existe (responde 404). */
public class RecursoNoEncontradoException extends RuntimeException {
    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
