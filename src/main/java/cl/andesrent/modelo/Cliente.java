package cl.andesrent.modelo;

import cl.andesrent.excepcion.ValidacionExcepcion;
import cl.andesrent.util.Validador;

import java.util.Objects;

public class Cliente {

    private final String rut;
    private String nombreCompleto;
    private String telefono;

    public Cliente(String rut, String nombreCompleto, String telefono) {
        this.rut = rut;
        this.nombreCompleto = nombreCompleto;
        this.telefono = telefono;
    }

    public String getRut() {
        return rut;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public void validar() throws ValidacionExcepcion {
        Validador.validarRut(rut);
        Validador.validarNombre(nombreCompleto);
        Validador.validarTelefono(telefono);
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Cliente)) {
            return false;
        }
        return rut.equals(((Cliente) otro).rut);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rut);
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}


