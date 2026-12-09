package es.daw.gimnasiojdbc.exception;

/** Se pide un socio o un monitor que no existe. */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
