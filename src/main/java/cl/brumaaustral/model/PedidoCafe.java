package cl.brumaaustral.model;

/**
 * Clase abstracta base (C1) para todos los pedidos de café.
 */
public abstract class PedidoCafe implements Preparable {
    private String codigo;
    private String nombreVariedad;
    private OrigenCafe origen;
    private int intensidad;
    private EstadoPedido estado;
    private Cliente cliente;

    protected PedidoCafe(String codigo, String nombreVariedad, OrigenCafe origen,
                         int intensidad, EstadoPedido estado, Cliente cliente) {
        this.codigo = codigo;
        this.nombreVariedad = nombreVariedad;
        this.origen = origen;
        this.intensidad = intensidad;
        this.estado = estado;
        this.cliente = cliente;
    }

    // Método polimórfico (C2): cada subtipo calcula su precio en CLP
    public abstract int calcularPrecioTotal();

    // Sobrecarga de método : permite calcular precio aplicando un porcentaje de descuento
    public int calcularPrecioTotal(int porcentajeDescuento) {
        int base = calcularPrecioTotal();
        if (porcentajeDescuento <= 0 || porcentajeDescuento > 100) {
            return base;
        }
        return base - (base * porcentajeDescuento / 100);
    }

    public abstract String getTipoTexto();

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombreVariedad() {
        return nombreVariedad;
    }

    public void setNombreVariedad(String nombreVariedad) {
        this.nombreVariedad = nombreVariedad;
    }

    public OrigenCafe getOrigen() {
        return origen;
    }

    public void setOrigen(OrigenCafe origen) {
        this.origen = origen;
    }

    public int getIntensidad() {
        return intensidad;
    }

    public void setIntensidad(int intensidad) {
        this.intensidad = intensidad;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public void setEstado(EstadoPedido estado) {
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }
}
