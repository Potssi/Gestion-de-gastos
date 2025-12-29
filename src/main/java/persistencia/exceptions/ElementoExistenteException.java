package persistencia.exceptions;

public class ElementoExistenteException extends Exception {
    public ElementoExistenteException(String mensaje) {
        super(mensaje);
    }
}