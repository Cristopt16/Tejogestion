package com.tejogestion.modulo4.modelo;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Representa el resumen consolidado de visitas y consumo de un cliente,
 * junto con los movimientos cronológicos consultados.
 */
public class HistorialCliente {
    private Integer idHistorial;
    private Integer refCliente;
    private int totalVisitas;
    private BigDecimal consumoAcumulado;
    private Timestamp ultimaVisita;
    private Timestamp fechaActualizacion;
    private Cliente cliente;
    private List<RegistroActividad> registros = new ArrayList<>();

    public HistorialCliente() {
        this.totalVisitas = 0;
        this.consumoAcumulado = BigDecimal.ZERO;
    }

    public static class RegistroActividad {
        private Timestamp fechaHora;
        private String tipoServicio; // Reservas, Bar, Fidelizacion
        private String descripcion;
        private BigDecimal monto;
        private int puntos;
        private String estado;

        public RegistroActividad(Timestamp fechaHora, String tipoServicio, String descripcion,
                                 BigDecimal monto, int puntos, String estado) {
            this.fechaHora = fechaHora;
            this.tipoServicio = tipoServicio;
            this.descripcion = descripcion;
            this.monto = monto != null ? monto : BigDecimal.ZERO;
            this.puntos = puntos;
            this.estado = estado;
        }

        public Timestamp getFechaHora() { return fechaHora; }
        public String getTipoServicio() { return tipoServicio; }
        public String getDescripcion() { return descripcion; }
        public BigDecimal getMonto() { return monto; }
        public int getPuntos() { return puntos; }
        public String getEstado() { return estado; }
    }

    public Integer getIdHistorial() { return idHistorial; }
    public void setIdHistorial(Integer idHistorial) { this.idHistorial = idHistorial; }
    public Integer getRefCliente() { return refCliente; }
    public void setRefCliente(Integer refCliente) { this.refCliente = refCliente; }
    public int getTotalVisitas() { return totalVisitas; }
    public void setTotalVisitas(int totalVisitas) { this.totalVisitas = totalVisitas; }
    public BigDecimal getConsumoAcumulado() { return consumoAcumulado; }
    public void setConsumoAcumulado(BigDecimal consumoAcumulado) {
        this.consumoAcumulado = consumoAcumulado != null ? consumoAcumulado : BigDecimal.ZERO;
    }
    public Timestamp getUltimaVisita() { return ultimaVisita; }
    public void setUltimaVisita(Timestamp ultimaVisita) { this.ultimaVisita = ultimaVisita; }
    public Timestamp getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(Timestamp fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
    public List<RegistroActividad> getRegistros() { return registros; }
    public void setRegistros(List<RegistroActividad> registros) {
        this.registros = registros != null ? registros : new ArrayList<>();
    }
}
