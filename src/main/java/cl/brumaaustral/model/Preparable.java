package cl.brumaaustral.model;

/**
 * Contrato común (C3) para emitir el detalle técnico de empaque
 * y calcular los minutos estimados de preparación de cada pedido.
 */
public interface Preparable {
    String generarDetalleEmpaque();
    int calcularMinutosPreparacion();
}
