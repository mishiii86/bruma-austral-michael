package cl.brumaaustral.controller;

import cl.brumaaustral.exception.LimitePedidosException;
import cl.brumaaustral.exception.PersistenciaException;
import cl.brumaaustral.exception.ValidacionException;
import cl.brumaaustral.model.Cliente;
import cl.brumaaustral.model.EstadoPedido;
import cl.brumaaustral.model.OrigenCafe;
import cl.brumaaustral.model.PedidoCafe;
import cl.brumaaustral.model.PedidoCapsulas;
import cl.brumaaustral.model.PedidoGrano;
import cl.brumaaustral.model.PedidoMolido;
import cl.brumaaustral.repository.BrumaRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class PedidoFormController {

    @FXML private Label lblTitulo;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtVariedad;
    @FXML private ComboBox<OrigenCafe> cbOrigen;
    @FXML private TextField txtIntensidad;
    @FXML private ComboBox<EstadoPedido> cbEstado;
    
    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private CheckBox chkNuevoCliente;
    @FXML private VBox boxNuevoCliente;
    @FXML private TextField txtRutCliente;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtTelefonoCliente;
    @FXML private TextField txtCorreoCliente;
    
    @FXML private VBox boxGrano;
    @FXML private TextField txtPesoGramos;
    @FXML private ComboBox<String> cbNivelTueste;

    @FXML private VBox boxMolido;
    @FXML private TextField txtCantidadBolsas;
    @FXML private ComboBox<String> cbTipoMolienda;

    @FXML private VBox boxCapsulas;
    @FXML private TextField txtCantidadCajas;
    @FXML private ComboBox<String> cbCompatibilidad;

    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;

    private BrumaRepository repository;
    private PedidoCafe pedidoEnEdicion;
    private boolean guardadoExitoso = false;

    @FXML
    public void initialize() {
        cbTipo.getItems().addAll("Café en grano", "Café molido", "Cápsulas");
        cbOrigen.getItems().setAll(OrigenCafe.values());
        cbEstado.getItems().setAll(EstadoPedido.values());

        cbNivelTueste.getItems().addAll("Claro", "Medio", "Oscuro");
        cbTipoMolienda.getItems().addAll("Espresso", "Filtrado", "Prensa francesa", "Moka");
        cbCompatibilidad.getItems().addAll("Nespresso", "Dolce Gusto", "Compostable Pro");
        
        cbTipo.valueProperty().addListener((obs, oldVal, newVal) -> actualizarPanelesPorTipo(newVal));
        
        chkNuevoCliente.selectedProperty().addListener((obs, oldVal, esNuevo) -> {
            boxNuevoCliente.setDisable(!esNuevo);
            cbCliente.setDisable(esNuevo);
        });
        boxNuevoCliente.setDisable(true);
    }

    public void inicializarDatos(BrumaRepository repository, PedidoCafe pedidoAEditar) {
        this.repository = repository;
        this.pedidoEnEdicion = pedidoAEditar;
        cbCliente.setItems(repository.getClientesObservable());

        if (pedidoAEditar == null) {
            lblTitulo.setText("Registrar Nuevo Pedido");
            cbTipo.setValue("Café en grano");
            cbOrigen.setValue(OrigenCafe.COLOMBIA);
            cbEstado.setValue(EstadoPedido.RECIBIDO);
            cbEstado.setDisable(true); // C6: Todo pedido nuevo se registra en Recibido
            if (!repository.getClientesObservable().isEmpty()) {
                cbCliente.getSelectionModel().selectFirst();
            }
            actualizarPanelesPorTipo("Café en grano");
        } else {
            lblTitulo.setText("Editar Pedido " + pedidoAEditar.getCodigo());
            txtCodigo.setText(pedidoAEditar.getCodigo());
            txtCodigo.setDisable(true); // C5 / RF4: Código no modificable al editar

            txtVariedad.setText(pedidoAEditar.getNombreVariedad());
            cbOrigen.setValue(pedidoAEditar.getOrigen());
            txtIntensidad.setText(String.valueOf(pedidoAEditar.getIntensidad()));
            cbEstado.setValue(pedidoAEditar.getEstado());
            cbEstado.setDisable(false);

            // Seleccionar cliente actual
            for (Cliente c : repository.getClientesObservable()) {
                if (c.getRut().equalsIgnoreCase(pedidoAEditar.getCliente().getRut())) {
                    cbCliente.setValue(c);
                    break;
                }
            }

            if (pedidoAEditar instanceof PedidoGrano g) {
                cbTipo.setValue("Café en grano");
                txtPesoGramos.setText(String.valueOf(g.getPesoGramos()));
                cbNivelTueste.setValue(g.getNivelTueste());
            } else if (pedidoAEditar instanceof PedidoMolido m) {
                cbTipo.setValue("Café molido");
                txtCantidadBolsas.setText(String.valueOf(m.getCantidadBolsas()));
                cbTipoMolienda.setValue(m.getTipoMolienda());
            } else if (pedidoAEditar instanceof PedidoCapsulas cap) {
                cbTipo.setValue("Cápsulas");
                txtCantidadCajas.setText(String.valueOf(cap.getCantidadCajas()));
                cbCompatibilidad.setValue(cap.getCompatibilidad());
            }
            actualizarPanelesPorTipo(cbTipo.getValue());
        }
    }

    private void actualizarPanelesPorTipo(String tipo) {
        boolean esGrano = "Café en grano".equals(tipo);
        boolean esMolido = "Café molido".equals(tipo);
        boolean esCapsulas = "Cápsulas".equals(tipo);

        boxGrano.setDisable(!esGrano);
        boxMolido.setDisable(!esMolido);
        boxCapsulas.setDisable(!esCapsulas);
    }

    @FXML
    private void onGuardar() {
        try {
            String codigo = txtCodigo.getText().trim().toUpperCase();
            if (!codigo.matches("^CAF-\\d{4}$")) {
                throw new ValidacionException("El código debe tener el formato CAF-XXXX (ej: CAF-1005).");
            }

            String variedad = txtVariedad.getText().trim();
            if (variedad.length() < 3 || variedad.length() > 60) {
                throw new ValidacionException("El nombre de la variedad debe tener entre 3 y 60 caracteres.");
            }

            if (cbOrigen.getValue() == null || cbTipo.getValue() == null || cbEstado.getValue() == null) {
                throw new ValidacionException("Debes seleccionar tipo, origen y estado del pedido.");
            }

            int intensidad = parsearEntero(txtIntensidad.getText(), "intensidad", 1, 10);
            Cliente cliente = obtenerORegistrarCliente();
            PedidoCafe pedido = construirPedido(codigo, variedad, intensidad, cliente);

            if (pedidoEnEdicion == null) {
                repository.registrarPedido(pedido);
            } else {
                repository.actualizarPedido(pedido, pedidoEnEdicion.getCliente().getRut());
            }

            guardadoExitoso = true;
            cerrarVentana();

        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos inválidos", e.getMessage());
        } catch (LimitePedidosException e) {
            // Regla R2: Mensaje claro indicando el motivo del rechazo
            mostrarAlerta(Alert.AlertType.ERROR, "Límite de pedidos alcanzado (R2)", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
        }
    }

    private Cliente obtenerORegistrarCliente() throws ValidacionException, PersistenciaException {
        if (!chkNuevoCliente.isSelected()) {
            Cliente seleccionado = cbCliente.getValue();
            if (seleccionado == null) {
                throw new ValidacionException("Debes seleccionar un cliente existente o registrar uno nuevo.");
            }
            return seleccionado;
        }

        String rut = txtRutCliente.getText().trim().toUpperCase();
        String nombre = txtNombreCliente.getText().trim();
        String telefono = txtTelefonoCliente.getText().trim();
        String correo = txtCorreoCliente.getText().trim();

        if (!rut.matches("^\\d{7,8}-[0-9K]$")) {
            throw new ValidacionException("El RUT debe tener formato sin puntos y con guion (ej: 18452310-4).");
        }
        if (nombre.isEmpty()) {
            throw new ValidacionException("El nombre completo del cliente es obligatorio.");
        }
        if (!telefono.matches("^\\d{9}$")) {
            throw new ValidacionException("El teléfono del cliente debe tener exactamente 9 dígitos.");
        }
        if (!correo.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new ValidacionException("El correo electrónico del cliente no tiene un formato válido.");
        }

        Cliente nuevo = new Cliente(rut, nombre, telefono, correo);
        repository.registrarCliente(nuevo);
        return nuevo;
    }

    private PedidoCafe construirPedido(String codigo, String variedad, int intensidad, Cliente cliente)
            throws ValidacionException {

        String tipo = cbTipo.getValue();
        OrigenCafe origen = cbOrigen.getValue();
        EstadoPedido estado = cbEstado.getValue();

        switch (tipo) {
            case "Café en grano":
                int peso = parsearEntero(txtPesoGramos.getText(), "peso en gramos", 250, 5000);
                String tueste = cbNivelTueste.getValue();
                if (tueste == null) {
                    throw new ValidacionException("Selecciona el nivel de tueste para café en grano.");
                }
                return new PedidoGrano(codigo, variedad, origen, intensidad, estado, cliente, peso, tueste);

            case "Café molido":
                int bolsas = parsearEntero(txtCantidadBolsas.getText(), "cantidad de bolsas", 1, 20);
                String molienda = cbTipoMolienda.getValue();
                if (molienda == null) {
                    throw new ValidacionException("Selecciona el tipo de molienda para café molido.");
                }
                return new PedidoMolido(codigo, variedad, origen, intensidad, estado, cliente, bolsas, molienda);

            case "Cápsulas":
                int cajas = parsearEntero(txtCantidadCajas.getText(), "cantidad de cajas", 1, 15);
                String compat = cbCompatibilidad.getValue();
                if (compat == null) {
                    throw new ValidacionException("Selecciona la compatibilidad para las cápsulas.");
                }
                return new PedidoCapsulas(codigo, variedad, origen, intensidad, estado, cliente, cajas, compat);

            default:
                throw new ValidacionException("Tipo de pedido no reconocido.");
        }
    }

    private int parsearEntero(String texto, String campo, int min, int max) throws ValidacionException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new ValidacionException("El campo '" + campo + "' es obligatorio.");
        }
        try {
            int valor = Integer.parseInt(texto.trim());
            if (valor < min || valor > max) {
                throw new ValidacionException(
                        String.format("El campo '%s' debe estar entre %d y %d.", campo, min, max));
            }
            return valor;
        } catch (NumberFormatException e) {
            throw new ValidacionException("El campo '" + campo + "' debe ser un número entero válido.");
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnCancelar.getScene().getWindow();
        stage.close();
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
