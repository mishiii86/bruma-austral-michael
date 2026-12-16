package cl.brumaaustral.controller;

import cl.brumaaustral.exception.PersistenciaException;
import cl.brumaaustral.model.PedidoCafe;
import cl.brumaaustral.repository.BrumaRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private TableView<PedidoCafe> tablaPedidos;
    @FXML private TableColumn<PedidoCafe, String> colCodigo;
    @FXML private TableColumn<PedidoCafe, String> colTipo;
    @FXML private TableColumn<PedidoCafe, String> colVariedad;
    @FXML private TableColumn<PedidoCafe, String> colCliente;
    @FXML private TableColumn<PedidoCafe, String> colEstado;
    @FXML private TableColumn<PedidoCafe, String> colPrecio;

    @FXML private Label lblTotalPedidos;
    @FXML private Label lblSumaValor;
    @FXML private Label lblDetalleSeleccion;

    @FXML private Button btnNuevo;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;

    private final BrumaRepository repository = new BrumaRepository();
    private FilteredList<PedidoCafe> pedidosFiltrados;
    private final NumberFormat formatoCLP = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));

    @FXML
    public void initialize() {
        configurarTabla();

        try {
            repository.cargarDatosIniciales();
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Conexión",
                    "No se pudieron cargar los pedidos desde MySQL.\n" + e.getMessage());
        }

        // Configurar búsqueda en tiempo real (RF3)
        pedidosFiltrados = new FilteredList<>(repository.getPedidosObservable(), p -> true);
        tablaPedidos.setItems(pedidosFiltrados);

        txtBuscar.textProperty().addListener((obs, valorAnterior, textoNuevo) -> {
            String filtro = textoNuevo == null ? "" : textoNuevo.trim().toLowerCase();
            pedidosFiltrados.setPredicate(pedido -> {
                if (filtro.isEmpty()) {
                    return true;
                }
                return pedido.getCodigo().toLowerCase().contains(filtro)
                        || pedido.getCliente().getNombreCompleto().toLowerCase().contains(filtro)
                        || pedido.getCliente().getRut().toLowerCase().contains(filtro);
            });
        });
        
        tablaPedidos.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            boolean haySeleccion = newSel != null;
            btnEditar.setDisable(!haySeleccion);
            btnEliminar.setDisable(!haySeleccion);
            if (haySeleccion) {
                lblDetalleSeleccion.setText(String.format("Empaque: %s | Tiempo estimado: %d min",
                        newSel.generarDetalleEmpaque(), newSel.calcularMinutosPreparacion()));
            } else {
                lblDetalleSeleccion.setText("Selecciona un pedido para ver su detalle técnico de empaque.");
            }
        });

        btnEditar.setDisable(true);
        btnEliminar.setDisable(true);
        actualizarIndicadores();
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCodigo()));
        colTipo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTipoTexto()));
        colVariedad.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNombreVariedad()));
        colCliente.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCliente().toString()));
        colEstado.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEstado().getEtiqueta()));
        colPrecio.setCellValueFactory(cell -> new SimpleStringProperty(
                formatoCLP.format(cell.getValue().calcularPrecioTotal())));
    }

    // Requisito I4: Indicadores permanentes actualizados tras cada operación
    private void actualizarIndicadores() {
        lblTotalPedidos.setText(String.valueOf(repository.obtenerCantidadPedidos()));
        lblSumaValor.setText(formatoCLP.format(repository.obtenerSumaValorCalculado()));
    }

    @FXML
    private void onNuevoPedido() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditarPedido() {
        PedidoCafe seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Debes seleccionar un pedido de la tabla.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void onEliminarPedido() {
        PedidoCafe seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Debes seleccionar un pedido para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar el pedido " + seleccionado.getCodigo() + "?");
        confirmacion.setContentText("Esta acción eliminará el registro de la base de datos.");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                repository.eliminarPedido(seleccionado);
                actualizarIndicadores();
                tablaPedidos.refresh();
            } catch (PersistenciaException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage());
            }
        }
    }

    private void abrirFormulario(PedidoCafe pedidoAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/cl/brumaaustral/view/PedidoFormView.fxml"));
            Parent root = loader.load();

            PedidoFormController formController = loader.getController();
            formController.inicializarDatos(repository, pedidoAEditar);

            Stage stage = new Stage();
            stage.setTitle(pedidoAEditar == null ? "Registrar Nuevo Pedido" : "Editar Pedido " + pedidoAEditar.getCodigo());
            stage.initModality(Modality.APPLICATION_MODAL);
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/cl/brumaaustral/css/styles.css").toExternalForm());
            stage.setScene(scene);
            stage.setResizable(false);
            stage.showAndWait();

            if (formController.isGuardadoExitoso()) {
                tablaPedidos.refresh();
                actualizarIndicadores();
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de interfaz",
                    "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
