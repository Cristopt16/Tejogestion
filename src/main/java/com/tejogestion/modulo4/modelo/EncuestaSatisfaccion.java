package com.tejogestion.modulo4.modelo;

import java.sql.Timestamp;

/**
 * Representa una encuesta de satisfacción registrada por un cliente.
 */
public class EncuestaSatisfaccion {
    private Integer idEncuesta;
    private Integer refCliente;
    private Integer refUsuario;
    private String documentoCliente;
    private int calificacion;
    private String comentario;
    private Timestamp fechaHora;
    private String nombreCliente;

    public EncuestaSatisfaccion() {}

    public EncuestaSatisfaccion(String documentoCliente, int calificacion, String comentario) {
        this.documentoCliente = documentoCliente;
        this.calificacion = calificacion;
        this.comentario = comentario;
    }

    public Integer getIdEncuesta() { return idEncuesta; }
    public void setIdEncuesta(Integer idEncuesta) { this.idEncuesta = idEncuesta; }
    public Integer getRefCliente() { return refCliente; }
    public void setRefCliente(Integer refCliente) { this.refCliente = refCliente; }
    public Integer getRefUsuario() { return refUsuario; }
    public void setRefUsuario(Integer refUsuario) { this.refUsuario = refUsuario; }
    public String getDocumentoCliente() { return documentoCliente; }
    public void setDocumentoCliente(String documentoCliente) { this.documentoCliente = documentoCliente; }
    public int getCalificacion() { return calificacion; }
    public void setCalificacion(int calificacion) { this.calificacion = calificacion; }
    public String getComentario() { return comentario; }
    public void setComentario(String comentario) { this.comentario = comentario; }
    public Timestamp getFechaHora() { return fechaHora; }
    public void setFechaHora(Timestamp fechaHora) { this.fechaHora = fechaHora; }
    public String getNombreCliente() { return nombreCliente; }
    public void setNombreCliente(String nombreCliente) { this.nombreCliente = nombreCliente; }
}
