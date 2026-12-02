package com.tejogestion.modulo4.modelo;

import java.sql.Timestamp;

/**
 * Representa el perfil de un cliente dentro del programa de fidelización.
 */
public class Cliente {
    private Integer idCliente;
    private String documento;
    private String nombre;
    private String apellido;
    private String nombreCompleto;
    private String telefono;
    private String correo;
    private int puntosAcumulados;
    private String estado;
    private Timestamp fechaRegistro;

    public Cliente() {
        this.puntosAcumulados = 0;
        this.estado = "ACTIVO";
    }

    public Cliente(String documento, String nombreCompleto, String telefono, String correo) {
        this();
        this.documento = documento;
        setNombreCompleto(nombreCompleto);
        this.telefono = telefono;
        this.correo = correo;
    }

    public Integer getIdCliente() { return idCliente; }
    public void setIdCliente(Integer idCliente) { this.idCliente = idCliente; }

    public String getDocumento() { return documento; }
    public void setDocumento(String documento) { this.documento = documento; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }

    public String getNombreCompleto() {
        if (nombreCompleto != null && !nombreCompleto.trim().isEmpty()) {
            return nombreCompleto;
        }
        String n = nombre != null ? nombre.trim() : "";
        String a = apellido != null ? apellido.trim() : "";
        return (n + " " + a).trim();
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto != null ? nombreCompleto.trim() : null;
        if (this.nombreCompleto != null && !this.nombreCompleto.isEmpty()) {
            String[] partes = this.nombreCompleto.split("\\s+", 2);
            this.nombre = partes[0];
            this.apellido = partes.length > 1 ? partes[1] : null;
        }
    }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public int getPuntosAcumulados() { return puntosAcumulados; }
    public void setPuntosAcumulados(int puntosAcumulados) { this.puntosAcumulados = puntosAcumulados; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public Timestamp getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(Timestamp fechaRegistro) { this.fechaRegistro = fechaRegistro; }
}
