package com.backend.model;

/**
 * Entidad que representa un género audiovisual en la tabla {@code generos}.
 */
public class Genero {

    private int idGenero;
    private String nombreGenero;

    public Genero() {
    }

    public int getIdGenero() {
        return idGenero;
    }

    public void setIdGenero(int idGenero) {
        this.idGenero = idGenero;
    }

    public String getNombreGenero() {
        return nombreGenero;
    }

    public void setNombreGenero(String nombreGenero) {
        this.nombreGenero = nombreGenero;
    }
}
