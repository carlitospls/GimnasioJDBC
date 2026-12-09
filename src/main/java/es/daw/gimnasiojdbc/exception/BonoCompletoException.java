package es.daw.gimnasiojdbc.exception;

public class BonoCompletoException extends RuntimeException {
    public BonoCompletoException(String asistente, Integer sesiones) {
        super(asistente + "ya tiene el bono completo" + " (" + sesiones + ") " + "sesiones");
    }
}
