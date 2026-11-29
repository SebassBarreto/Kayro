package com.backend.model;

import java.time.LocalDateTime;

/**
 * Entidad que representa un registro de auditoría en la tabla {@code auditoria_resenas}.
 */
public class AuditoriaResena {

    private int idAuditoria;
    private int idResena;
    private Integer idUsuario; // acepta NULL (ON DELETE SET NULL)
    private LocalDateTime fechaEliminacion;

    public AuditoriaResena() {
    }

    public int getIdAuditoria() {
        return idAuditoria;
    }

    public void setIdAuditoria(int idAuditoria) {
        this.idAuditoria = idAuditoria;
    }

    public int getIdResena() {
        return idResena;
    }

    public void setIdResena(int idResena) {
        this.idResena = idResena;
    }

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Integer idUsuario) {
        this.idUsuario = idUsuario;
    }

    public LocalDateTime getFechaEliminacion() {
        return fechaEliminacion;
    }

    public void setFechaEliminacion(LocalDateTime fechaEliminacion) {
        this.fechaEliminacion = fechaEliminacion;
    }
}
