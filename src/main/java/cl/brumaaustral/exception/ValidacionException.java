package cl.brumaaustral.exception;

/**
 * Excepción lanzada cuando un dato ingresado no cumple con el formato o rango exigido.
 */
public class ValidacionException extends Exception {
    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}
