package cl.andesrent.dao;

import cl.andesrent.excepcion.PersistenciaExcepcion;
import cl.andesrent.modelo.Arriendo;
import cl.andesrent.modelo.Estado;

import java.util.List;
import java.util.Optional;

public interface ArriendoDAO {

    void insertar(Arriendo arriendo) throws PersistenciaExcepcion;

    void actualizar(Arriendo arriendo) throws PersistenciaExcepcion;

    void actualizarEstado(String codigo, Estado estado) throws PersistenciaExcepcion;

    void eliminar(String codigo) throws PersistenciaExcepcion;

    Optional<Arriendo> buscarPorCodigo(String codigo) throws PersistenciaExcepcion;

    List<Arriendo> listarTodos() throws PersistenciaExcepcion;

    boolean existeCodigo(String codigo) throws PersistenciaExcepcion;

    int contarPorCliente(String rut) throws PersistenciaExcepcion;

    int contarActivosPorTipo(String prefijo) throws PersistenciaExcepcion;
}
