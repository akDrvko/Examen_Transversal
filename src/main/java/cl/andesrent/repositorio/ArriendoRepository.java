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

}
