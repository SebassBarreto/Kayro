package com.backend.model;

/**
 * Entidad que representa un director audiovisual en la tabla {@code directores}.
 */
public class Director {

    private int idDirector;
    private String nombreDirector;

    public Director() {
    }

    public int getIdDirector() {
        return idDirector;
    }

    public void setIdDirector(int idDirector) {
        this.idDirector = idDirector;
    }

    public String getNombreDirector() {
        return nombreDirector;
    }

    public void setNombreDirector(String nombreDirector) {
        this.nombreDirector = nombreDirector;
    }
}
