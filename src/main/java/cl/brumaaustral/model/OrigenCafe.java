package cl.brumaaustral.model;

public enum OrigenCafe {
    COLOMBIA("Colombia"),
    BRASIL("Brasil"),
    ETIOPIA("Etiopía"),
    PERU("Perú"),
    GUATEMALA("Guatemala");

    private final String etiqueta;

    OrigenCafe(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static OrigenCafe desdeEtiqueta(String texto) {
        for (OrigenCafe origen : values()) {
            if (origen.etiqueta.equalsIgnoreCase(texto)) {
                return origen;
            }
        }
        throw new IllegalArgumentException("Origen de café no válido: " + texto);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
