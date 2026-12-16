package cl.brumaaustral.dao;

import cl.brumaaustral.exception.PersistenciaException;
import cl.brumaaustral.model.PedidoCafe;
import java.util.List;
import java.util.Optional;

public interface PedidoDAO {
    List<PedidoCafe> listarTodos() throws PersistenciaException;
    Optional<PedidoCafe> buscarPorCodigo(String codigo) throws PersistenciaException;
    int contarPorCliente(String rutCliente) throws PersistenciaException;
    void insertar(PedidoCafe pedido) throws PersistenciaException;
    void actualizar(PedidoCafe pedido) throws PersistenciaException;
    void eliminar(String codigo) throws PersistenciaException;
}
