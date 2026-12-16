package cl.brumaaustral.exception;

/**
 * Excepción para la regla R2: se lanza cuando un cliente supera el máximo de pedidos permitidos.
 */
public class LimitePedidosException extends Exception {
    public LimitePedidosException(String mensaje) {
        super(mensaje);
    }
}
