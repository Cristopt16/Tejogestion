package com.tejogestion.modulo4.modelo;

import java.sql.Timestamp;

/**
 * Representa un beneficio canjeable por puntos en el catálogo de fidelización.
 */
public class Beneficio {
    private Integer idBeneficio;
    private String nombre;
    private String descripcion;
    private int puntosRequeridos;
    private boolean activo;
    private Timestamp fechaCreacion;

    public Beneficio() {
        this.activo = true;
    }

    public Beneficio(Integer idBeneficio, String nombre, String descripcion, int puntosRequeridos, boolean activo) {
        this.idBeneficio = idBeneficio;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.puntosRequeridos = puntosRequeridos;
        this.activo = activo;
    }

    public Integer getIdBeneficio() { return idBeneficio; }
    public void setIdBeneficio(Integer idBeneficio) { this.idBeneficio = idBeneficio; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public int getPuntosRequeridos() { return puntosRequeridos; }
    public void setPuntosRequeridos(int puntosRequeridos) { this.puntosRequeridos = puntosRequeridos; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
    public Timestamp getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(Timestamp fechaCreacion) { this.fechaCreacion = fechaCreacion; }
}
