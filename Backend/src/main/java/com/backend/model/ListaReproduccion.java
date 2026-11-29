package com.backend.model;

import java.time.LocalDate;

/**
 * Entidad que representa una lista de reproducción personalizada en la tabla {@code listas_reproduccion}.
 */
public class ListaReproduccion {

    private int idLista;
    private int idUsuario;
    private String nombre;
    private String descripcion; // acepta NULL
    private LocalDate fechaCreacion;

    public ListaReproduccion() {
    }

    public int getIdLista() {
        return idLista;
    }

    public void setIdLista(int idLista) {
        this.idLista = idLista;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public LocalDate getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDate fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
}
