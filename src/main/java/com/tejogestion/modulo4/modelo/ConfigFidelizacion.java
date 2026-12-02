package com.tejogestion.modulo4.modelo;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * Representa la configuración vigente de conversión de monto COP a puntos.
 */
public class ConfigFidelizacion {
    private Integer idConfig;
    private String nombreRegla;
    private BigDecimal valorPuntoCop;
    private int puntosPorUnidad;
    private boolean activa;
    private Timestamp fechaActualizacion;

    public ConfigFidelizacion() {
        this.nombreRegla = "Regla General";
        this.valorPuntoCop = new BigDecimal("1000.00");
        this.puntosPorUnidad = 1;
        this.activa = true;
    }

    public ConfigFidelizacion(Integer idConfig, String nombreRegla, BigDecimal valorPuntoCop,
                              int puntosPorUnidad, boolean activa) {
        this.idConfig = idConfig;
        this.nombreRegla = nombreRegla;
        this.valorPuntoCop = valorPuntoCop;
        this.puntosPorUnidad = puntosPorUnidad;
        this.activa = activa;
    }

    /**
     * Calcula los puntos enteros a otorgar usando división entera exacta:
     * floor(monto / valorPuntoCop) * puntosPorUnidad.
     */
    public int calcularPuntos(BigDecimal monto) {
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0
                || valorPuntoCop == null || valorPuntoCop.compareTo(BigDecimal.ZERO) <= 0) {
            return 0;
        }
        int unidades = monto.divideToIntegralValue(valorPuntoCop).intValue();
        return Math.max(0, unidades * puntosPorUnidad);
    }

    public Integer getIdConfig() { return idConfig; }
    public void setIdConfig(Integer idConfig) { this.idConfig = idConfig; }
    public String getNombreRegla() { return nombreRegla; }
    public void setNombreRegla(String nombreRegla) { this.nombreRegla = nombreRegla; }
    public BigDecimal getValorPuntoCop() { return valorPuntoCop; }
    public void setValorPuntoCop(BigDecimal valorPuntoCop) { this.valorPuntoCop = valorPuntoCop; }
    public int getPuntosPorUnidad() { return puntosPorUnidad; }
    public void setPuntosPorUnidad(int puntosPorUnidad) { this.puntosPorUnidad = puntosPorUnidad; }
    public boolean isActiva() { return activa; }
    public void setActiva(boolean activa) { this.activa = activa; }
    public Timestamp getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(Timestamp fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }
}
