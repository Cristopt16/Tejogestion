package com.tejogestion.modulo4.modelo;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * Representa un movimiento de acumulación o redención de puntos de un cliente.
 */
public class MovimientoPuntos {
    public static final String TIPO_ACUMULACION = "ACUMULACION";
    public static final String TIPO_REDENCION = "REDENCION";

    private Integer idMovimiento;
    private Integer refCliente;
    private Integer refUsuario;
    private Integer refVenta;
    private Integer refReserva;
    private Integer refBeneficio;
    private String tipoMovimiento;
    private int puntos;
    private BigDecimal montoAsociado;
    private String descripcion;
    private String codigoComprobante;
    private Timestamp fechaHora;
    private String nombreCliente;
    private String nombreBeneficio;
    private int saldoResultante;

    public MovimientoPuntos() {
        this.montoAsociado = BigDecimal.ZERO;
    }

    public Integer getIdMovimiento() { return idMovimiento; }
    public void setIdMovimiento(Integer idMovimiento) { this.idMovimiento = idMovimiento; }
    public Integer getRefCliente() { return refCliente; }
    public void setRefCliente(Integer refCliente) { this.refCliente = refCliente; }
    public Integer getRefUsuario() { return refUsuario; }
    public void setRefUsuario(Integer refUsuario) { this.refUsuario = refUsuario; }
    public Integer getRefVenta() { return refVenta; }
    public void setRefVenta(Integer refVenta) { this.refVenta = refVenta; }
    public Integer getRefReserva() { return refReserva; }
    public void setRefReserva(Integer refReserva) { this.refReserva = refReserva; }
    public Integer getRefBeneficio() { return refBeneficio; }
    public void setRefBeneficio(Integer refBeneficio) { this.refBeneficio = refBeneficio; }
    public String getTipoMovimiento() { return tipoMovimiento; }
    public void setTipoMovimiento(String tipoMovimiento) { this.tipoMovimiento = tipoMovimiento; }
    public int getPuntos() { return puntos; }
    public void setPuntos(int puntos) { this.puntos = puntos; }
    public BigDecimal getMontoAsociado() { return montoAsociado; }
    public void setMontoAsociado(BigDecimal montoAsociado) {
        this.montoAsociado = montoAsociado != null ? montoAsociado : BigDecimal.ZERO;
    }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getCodigoComprobante() { return codigoComprobante; }
    public void setCodigoComprobante(String codigoComprobante) { this.codigoComprobante = codigoComprobante; }
    public Timestamp getFechaHora() { return fechaHora; }
    public void setFechaHora(Timestamp fechaHora) { this.fechaHora = fechaHora; }
    public String getNombreCliente() { return nombreCliente; }
    public void setNombreCliente(String nombreCliente) { this.nombreCliente = nombreCliente; }
    public String getNombreBeneficio() { return nombreBeneficio; }
    public void setNombreBeneficio(String nombreBeneficio) { this.nombreBeneficio = nombreBeneficio; }
    public int getSaldoResultante() { return saldoResultante; }
    public void setSaldoResultante(int saldoResultante) { this.saldoResultante = saldoResultante; }
}
