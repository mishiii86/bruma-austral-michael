package cl.brumaaustral.model;

public class PedidoMolido extends PedidoCafe {
    private int cantidadBolsas;
    private String tipoMolienda; // Espresso, Filtrado, Prensa francesa, Moka

    public PedidoMolido(String codigo, String nombreVariedad, OrigenCafe origen, int intensidad,
                        EstadoPedido estado, Cliente cliente, int cantidadBolsas, String tipoMolienda) {
        super(codigo, nombreVariedad, origen, intensidad, estado, cliente);
        this.cantidadBolsas = cantidadBolsas;
        this.tipoMolienda = tipoMolienda;
    }

    @Override
    public int calcularPrecioTotal() {
        int recargoPorBolsa = 0;
        if ("Espresso".equalsIgnoreCase(tipoMolienda)) {
            recargoPorBolsa = 1200;
        } else if ("Moka".equalsIgnoreCase(tipoMolienda)) {
            recargoPorBolsa = 600;
        }
        return cantidadBolsas * (8500 + recargoPorBolsa);
    }

    @Override
    public String generarDetalleEmpaque() {
        return String.format("%d bolsa(s) de 250 g | Molienda %s | Sellado hermético",
                cantidadBolsas, tipoMolienda);
    }

    @Override
    public int calcularMinutosPreparacion() {
        return 8 + (cantidadBolsas * 2);
    }

    @Override
    public String getTipoTexto() {
        return "Café molido";
    }

    public int getCantidadBolsas() {
        return cantidadBolsas;
    }

    public void setCantidadBolsas(int cantidadBolsas) {
        this.cantidadBolsas = cantidadBolsas;
    }

    public String getTipoMolienda() {
        return tipoMolienda;
    }

    public void setTipoMolienda(String tipoMolienda) {
        this.tipoMolienda = tipoMolienda;
    }
}
