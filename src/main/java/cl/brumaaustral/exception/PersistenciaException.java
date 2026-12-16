package cl.brumaaustral.exception;

/**
 * Excepción para errores al comunicarse con la base de datos MySQL.
 */
public class PersistenciaException extends Exception {
    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }
}
