package cl.brumaaustral.repository;

import cl.brumaaustral.dao.ClienteDAO;
import cl.brumaaustral.dao.ClienteDAOImpl;
import cl.brumaaustral.dao.PedidoDAO;
import cl.brumaaustral.dao.PedidoDAOImpl;
import cl.brumaaustral.exception.LimitePedidosException;
import cl.brumaaustral.exception.PersistenciaException;
import cl.brumaaustral.exception.ValidacionException;
import cl.brumaaustral.model.Cliente;
import cl.brumaaustral.model.PedidoCafe;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.List;


public class BrumaRepository {


    public static final int MAX_PEDIDOS_POR_CLIENTE = 3;

    private final PedidoDAO pedidoDAO;
    private final ClienteDAO clienteDAO;
    private final ObservableList<PedidoCafe> pedidosObservable;
    private final ObservableList<Cliente> clientesObservable;

    public BrumaRepository() {
        this.pedidoDAO = new PedidoDAOImpl();
        this.clienteDAO = new ClienteDAOImpl();
        this.pedidosObservable = FXCollections.observableArrayList();
        this.clientesObservable = FXCollections.observableArrayList();
    }

    public void cargarDatosIniciales() throws PersistenciaException {
        List<Cliente> clientes = clienteDAO.listarTodos();
        clientesObservable.setAll(clientes);

        List<PedidoCafe> pedidos = pedidoDAO.listarTodos();
        pedidosObservable.setAll(pedidos);
    }

    public ObservableList<PedidoCafe> getPedidosObservable() {
        return pedidosObservable;
    }

    public ObservableList<Cliente> getClientesObservable() {
        return clientesObservable;
    }

    public void registrarCliente(Cliente cliente) throws ValidacionException, PersistenciaException {
        if (clienteDAO.buscarPorRut(cliente.getRut()).isPresent()) {
            throw new ValidacionException("Ya existe un cliente registrado con el RUT " + cliente.getRut());
        }
        clienteDAO.insertar(cliente);
        clientesObservable.add(cliente);
    }

    public void registrarPedido(PedidoCafe pedido)
            throws ValidacionException, LimitePedidosException, PersistenciaException {

        if (pedidoDAO.buscarPorCodigo(pedido.getCodigo()).isPresent()) {
            throw new ValidacionException("Ya existe un pedido con el código " + pedido.getCodigo());
        }

        // Regla R2: Validar límite de pedidos por cliente
        int pedidosActuales = pedidoDAO.contarPorCliente(pedido.getCliente().getRut());
        if (pedidosActuales >= MAX_PEDIDOS_POR_CLIENTE) {
            throw new LimitePedidosException(
                    String.format("El cliente %s (%s) ya alcanzó el límite máximo de %d pedidos permitidos.",
                            pedido.getCliente().getNombreCompleto(),
                            pedido.getCliente().getRut(),
                            MAX_PEDIDOS_POR_CLIENTE)
            );
        }

        pedidoDAO.insertar(pedido);
        pedidosObservable.add(pedido);
    }

    public void actualizarPedido(PedidoCafe pedidoEditado, String rutClienteAnterior)
            throws LimitePedidosException, PersistenciaException {

        String nuevoRut = pedidoEditado.getCliente().getRut();
    
        if (!nuevoRut.equalsIgnoreCase(rutClienteAnterior)) {
            int pedidosNuevoCliente = pedidoDAO.contarPorCliente(nuevoRut);
            if (pedidosNuevoCliente >= MAX_PEDIDOS_POR_CLIENTE) {
                throw new LimitePedidosException(
                        String.format("No se puede reasignar: el cliente %s (%s) ya tiene el máximo de %d pedidos.",
                                pedidoEditado.getCliente().getNombreCompleto(),
                                nuevoRut,
                                MAX_PEDIDOS_POR_CLIENTE)
                );
            }
        }

        pedidoDAO.actualizar(pedidoEditado);

        for (int i = 0; i < pedidosObservable.size(); i++) {
            if (pedidosObservable.get(i).getCodigo().equals(pedidoEditado.getCodigo())) {
                pedidosObservable.set(i, pedidoEditado);
                break;
            }
        }
    }

    public void eliminarPedido(PedidoCafe pedido) throws PersistenciaException {
        pedidoDAO.eliminar(pedido.getCodigo());
        pedidosObservable.removeIf(p -> p.getCodigo().equals(pedido.getCodigo()));
    }

    public int obtenerCantidadPedidos() {
        return pedidosObservable.size();
    }

    public int obtenerSumaValorCalculado() {
        int suma = 0;
        for (PedidoCafe p : pedidosObservable) {
            suma += p.calcularPrecioTotal();
        }
        return suma;
    }
}
