package cl.brumaaustral.model;

public enum EstadoPedido {
    RECIBIDO("Recibido"),
    EN_PREPARACION("En preparación"),
    LISTO("Listo"),
    ENTREGADO("Entregado");

    private final String etiqueta;

    EstadoPedido(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static EstadoPedido desdeEtiqueta(String texto) {
        for (EstadoPedido estado : values()) {
            if (estado.etiqueta.equalsIgnoreCase(texto)) {
                return estado;
            }
        }
        throw new IllegalArgumentException("Estado de pedido no válido: " + texto);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
