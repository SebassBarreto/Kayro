package com.backend.model;

import java.time.LocalDate;

/**
 * Entidad que representa un contenido marcado como favorito en la tabla {@code favoritos}.
 */
public class Favorito {

    private int idUsuario;
    private int idContenido;
    private LocalDate fechaMarcado;

    public Favorito() {
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public int getIdContenido() {
        return idContenido;
    }

    public void setIdContenido(int idContenido) {
        this.idContenido = idContenido;
    }

    public LocalDate getFechaMarcado() {
        return fechaMarcado;
    }

    public void setFechaMarcado(LocalDate fechaMarcado) {
        this.fechaMarcado = fechaMarcado;
    }
}
