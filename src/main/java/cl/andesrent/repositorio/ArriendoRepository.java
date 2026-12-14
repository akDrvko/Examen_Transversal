package cl.andesrent.repositorio;


import cl.andesrent.dao.ArriendoDAO;
import cl.andesrent.excepcion.PersistenciaExcepcion;
import cl.andesrent.excepcion.ReglaNegocioExcepcion;
import cl.andesrent.excepcion.ValidacionExcepcion;
import cl.andesrent.modelo.Arriendo;
import cl.andesrent.modelo.Bicicleta;
import cl.andesrent.modelo.Carpa;
import cl.andesrent.modelo.ConGarantia;
import cl.andesrent.modelo.Estado;
import cl.andesrent.modelo.Kayak;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;


public class ArriendoRepository {

    public static final int MAX_ARRIENDOS_POR_CLIENTE = 3;

    private static final Map<String, Integer> CAPACIDAD_POR_TIPO = new HashMap<>();

    static {
        CAPACIDAD_POR_TIPO.put(Carpa.PREFIJO, 5);
        CAPACIDAD_POR_TIPO.put(Bicicleta.PREFIJO, 8);
        CAPACIDAD_POR_TIPO.put(Kayak.PREFIJO, 4);
    }

    private final ArriendoDAO dao;
    private final List<Arriendo> arriendos = new ArrayList<>();

    public ArriendoRepository(ArriendoDAO dao) {
        this.dao = dao;
    }

    public void cargar() throws PersistenciaExcepcion {
        List<Arriendo> desdeBD = dao.listarTodos();
        arriendos.clear();
        arriendos.addAll(desdeBD);
    }

    public List<Arriendo> listar() {
        return Collections.unmodifiableList(arriendos);
    }

    public static int capacidadMaxima(String prefijo) {
        return CAPACIDAD_POR_TIPO.getOrDefault(prefijo, 0);
    }

    public void registrar(Arriendo nuevo)
            throws ValidacionExcepcion, ReglaNegocioExcepcion, PersistenciaExcepcion {
        nuevo.validar();
        if (dao.existeCodigo(nuevo.getCodigo())) {
            throw new ReglaNegocioExcepcion("El código " + nuevo.getCodigo() + " ya está registrado.");
        }
        validarLimiteCliente(nuevo);
        int capacidad = capacidadMaxima(nuevo.getPrefijo());
        if (dao.contarActivosPorTipo(nuevo.getPrefijo()) >= capacidad) {
            throw new ReglaNegocioExcepcion("No hay disponibilidad: ya hay " + capacidad
                    + " equipos de tipo " + nuevo.getTipo().toLowerCase()
                    + " sin devolver (máximo permitido).");
        }
        nuevo.setEstado(Estado.RESERVADO);
        dao.insertar(nuevo);
        arriendos.add(nuevo);
    }

    public void modificar(Arriendo modificado)
            throws ValidacionExcepcion, ReglaNegocioExcepcion, PersistenciaExcepcion {
        Arriendo actual = buscar(modificado.getCodigo());
        if (actual == null) {
            throw new ReglaNegocioExcepcion("No existe el arriendo " + modificado.getCodigo() + ".");
        }
        if (actual.getEstado().esFinal()) {
            throw new ReglaNegocioExcepcion("Un arriendo devuelto no se puede modificar.");
        }
        modificado.setEstado(actual.getEstado());
        modificado.validar();
        if (!actual.getCliente().getRut().equals(modificado.getCliente().getRut())) {
            validarLimiteCliente(modificado);
        }
        dao.actualizar(modificado);
        ListIterator<Arriendo> it = arriendos.listIterator();
        while (it.hasNext()) {
            if (it.next().getCodigo().equals(modificado.getCodigo())) {
                it.set(modificado);
                break;
            }
        }
    }

    public Estado avanzarEstado(String codigo) throws ReglaNegocioExcepcion, PersistenciaExcepcion {
        Arriendo arriendo = buscar(codigo);
        if (arriendo == null) {
            throw new ReglaNegocioExcepcion("No existe el arriendo " + codigo + ".");
        }
        if (arriendo.getEstado().esFinal()) {
            throw new ReglaNegocioExcepcion("El arriendo " + codigo + " ya fue devuelto.");
        }
        Estado nuevoEstado = arriendo.getEstado().siguiente();
        dao.actualizarEstado(codigo, nuevoEstado);
        arriendo.setEstado(nuevoEstado);
        return nuevoEstado;
    }

    public void eliminar(String codigo) throws PersistenciaExcepcion {
        dao.eliminar(codigo);
        arriendos.removeIf(a -> a.getCodigo().equals(codigo));
    }

    public Arriendo buscar(String codigo) {
        for (Arriendo a : arriendos) {
            if (a.getCodigo().equals(codigo)) {
                return a;
            }
        }
        return null;
    }

    public int calcularGarantiasActivas() {
        int total = 0;
        for (Arriendo a : arriendos) {
            if (a.estaActivo() && a instanceof ConGarantia) {
                total += ((ConGarantia) a).calcularGarantia();
            }
        }
        return total;
    }

    public static int sumarCostos(List<? extends Arriendo> lista) {
        int total = 0;
        for (Arriendo a : lista) {
            total += a.calcularCostoTotal();
        }
        return total;
    }

    private void validarLimiteCliente(Arriendo arriendo)
            throws ReglaNegocioExcepcion, PersistenciaExcepcion {
        if (dao.contarPorCliente(arriendo.getCliente().getRut()) >= MAX_ARRIENDOS_POR_CLIENTE) {
            throw new ReglaNegocioExcepcion("El cliente " + arriendo.getCliente().getNombreCompleto()
                    + " ya tiene " + MAX_ARRIENDOS_POR_CLIENTE + " arriendos (máximo permitido).");
        }
    }

}

