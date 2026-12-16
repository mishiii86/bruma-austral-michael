package cl.brumaaustral.model;

public class PedidoCapsulas extends PedidoCafe {
    private int cantidadCajas;
    private String compatibilidad; // Nespresso, Dolce Gusto, Compostable Pro

    public PedidoCapsulas(String codigo, String nombreVariedad, OrigenCafe origen, int intensidad,
                          EstadoPedido estado, Cliente cliente, int cantidadCajas, String compatibilidad) {
        super(codigo, nombreVariedad, origen, intensidad, estado, cliente);
        this.cantidadCajas = cantidadCajas;
        this.compatibilidad = compatibilidad;
    }

    @Override
    public int calcularPrecioTotal() {
        int recargoPorCaja = 0;
        if ("Compostable Pro".equalsIgnoreCase(compatibilidad)) {
            recargoPorCaja = 1800;
        } else if ("Dolce Gusto".equalsIgnoreCase(compatibilidad)) {
            recargoPorCaja = 900;
        }
        return cantidadCajas * (6200 + recargoPorCaja);
    }

    @Override
    public String generarDetalleEmpaque() {
        return String.format("%d caja(s) x10 cápsulas | Sistema %s",
                cantidadCajas, compatibilidad);
    }

    @Override
    public int calcularMinutosPreparacion() {
        return 5 + cantidadCajas;
    }

    @Override
    public String getTipoTexto() {
        return "Cápsulas";
    }

    public int getCantidadCajas() {
        return cantidadCajas;
    }

    public void setCantidadCajas(int cantidadCajas) {
        this.cantidadCajas = cantidadCajas;
    }

    public String getCompatibilidad() {
        return compatibilidad;
    }

    public void setCompatibilidad(String compatibilidad) {
        this.compatibilidad = compatibilidad;
    }
}
