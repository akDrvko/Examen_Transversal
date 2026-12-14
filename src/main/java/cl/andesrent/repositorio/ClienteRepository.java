package cl.andesrent.repositorio;

import cl.andesrent.dao.ClienteDAO;
import cl.andesrent.excepcion.PersistenciaExcepcion;
import cl.andesrent.excepcion.ReglaNegocioExcepcion;
import cl.andesrent.excepcion.ValidacionExcepcion;
import cl.andesrent.modelo.Cliente;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;


public class ClienteRepository {

    private final ClienteDAO dao;
    private final List<Cliente> clientes = new ArrayList<>();

    public ClienteRepository(ClienteDAO dao) {
        this.dao = dao;
    }

    public void cargar() throws PersistenciaExcepcion {
        List<Cliente> desdeBD = dao.listarTodos();
        clientes.clear();
        clientes.addAll(desdeBD);
    }

    public List<Cliente> listar() {
        return Collections.unmodifiableList(clientes);
    }

    public void registrar(Cliente nuevo)
            throws ValidacionExcepcion, ReglaNegocioExcepcion, PersistenciaExcepcion {
        nuevo.validar();
        if (dao.existe(nuevo.getRut())) {
            throw new ReglaNegocioExcepcion("Ya existe un cliente con el RUT " + nuevo.getRut() + ".");
        }
        dao.insertar(nuevo);
        clientes.add(nuevo);
    }

    public void modificar(Cliente modificado)
            throws ValidacionExcepcion, ReglaNegocioExcepcion, PersistenciaExcepcion {
        modificado.validar();
        if (!dao.existe(modificado.getRut())) {
            throw new ReglaNegocioExcepcion("No existe un cliente con el RUT " + modificado.getRut() + ".");
        }
        dao.actualizar(modificado);
        for (int i = 0; i < clientes.size(); i++) {
            if (clientes.get(i).getRut().equals(modificado.getRut())) {
                clientes.set(i, modificado);
                break;
            }
        }
    }

    public void eliminar(String rut) throws ReglaNegocioExcepcion, PersistenciaExcepcion {
        if (dao.tieneArriendos(rut)) {
            throw new ReglaNegocioExcepcion(
                    "No se puede eliminar el cliente porque tiene arriendos registrados.");
        }
        dao.eliminar(rut);
        Iterator<Cliente> it = clientes.iterator();
        while (it.hasNext()) {
            if (it.next().getRut().equals(rut)) {
                it.remove();
                break;
            }
        }
    }

}
