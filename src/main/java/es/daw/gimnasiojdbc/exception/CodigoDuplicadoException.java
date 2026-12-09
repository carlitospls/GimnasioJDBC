package es.daw.gimnasiojdbc.exception;

/** Regla de negocio: no puede haber dos socios con el mismo código. */
public class CodigoDuplicadoException extends RuntimeException {

    public CodigoDuplicadoException(String codigo) {
        super("Ya existe un socio con el código " + codigo);
    }
}