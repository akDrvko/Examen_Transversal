package cl.andesrent.dao;

import cl.andesrent.excepcion.PersistenciaExcepcion;
import cl.andesrent.modelo.Cliente;

import java.util.List;
import java.util.Optional;

public interface ClienteDAO {

    void insertar(Cliente cliente) throws PersistenciaExcepcion;

    void actualizar(Cliente cliente) throws PersistenciaExcepcion;

    void eliminar(String rut) throws PersistenciaExcepcion;

    Optional<Cliente> buscarPorRut(String rut) throws PersistenciaExcepcion;

    List<Cliente> listarTodos() throws PersistenciaExcepcion;

    boolean existe(String rut) throws PersistenciaExcepcion;

    boolean tieneArriendos(String rut) throws PersistenciaExcepcion;


}
