package cl.brumaaustral.model;

public class PedidoGrano extends PedidoCafe {
    private int pesoGramos;
    private String nivelTueste; // Claro, Medio, Oscuro

    public PedidoGrano(String codigo, String nombreVariedad, OrigenCafe origen, int intensidad,
                       EstadoPedido estado, Cliente cliente, int pesoGramos, String nivelTueste) {
        super(codigo, nombreVariedad, origen, intensidad, estado, cliente);
        this.pesoGramos = pesoGramos;
        this.nivelTueste = nivelTueste;
    }

    @Override
    public int calcularPrecioTotal() {
        int base = pesoGramos * 32;
        int recargo = 0;
        if ("Oscuro".equalsIgnoreCase(nivelTueste)) {
            recargo = 1500;
        } else if ("Claro".equalsIgnoreCase(nivelTueste)) {
            recargo = 1000;
        }
        return base + recargo;
    }

    @Override
    public String generarDetalleEmpaque() {
        return String.format("Bolsa valvulada de %d g | Variedad %s | Tueste %s",
                pesoGramos, getNombreVariedad(), nivelTueste);
    }

    @Override
    public int calcularMinutosPreparacion() {
        return 10 + (pesoGramos / 500) * 3;
    }

    @Override
    public String getTipoTexto() {
        return "Café en grano";
    }

    public int getPesoGramos() {
        return pesoGramos;
    }

    public void setPesoGramos(int pesoGramos) {
        this.pesoGramos = pesoGramos;
    }

    public String getNivelTueste() {
        return nivelTueste;
    }

    public void setNivelTueste(String nivelTueste) {
        this.nivelTueste = nivelTueste;
    }
}
