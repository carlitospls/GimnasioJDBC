package es.daw.gimnasiojdbc.exception;

public class SinSesionesException extends RuntimeException {
    public SinSesionesException(String asistente) {
        super(asistente + " no tiene sesiones en su bono");
    }
}
