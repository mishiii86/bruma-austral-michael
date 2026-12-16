package cl.brumaaustral.dao;

import cl.brumaaustral.exception.PersistenciaException;
import cl.brumaaustral.model.Cliente;
import java.util.List;
import java.util.Optional;

public interface ClienteDAO {
    List<Cliente> listarTodos() throws PersistenciaException;
    Optional<Cliente> buscarPorRut(String rut) throws PersistenciaException;
    void insertar(Cliente cliente) throws PersistenciaException;
}
