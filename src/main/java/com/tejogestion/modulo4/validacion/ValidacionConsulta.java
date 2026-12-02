package com.tejogestion.modulo4.validacion;

import java.sql.Date;

/**
 * Validaciones para filtros de consulta de historial de clientes.
 */
public class ValidacionConsulta {

    public static void validarRangoFechas(Date fechaInicio, Date fechaFin) {
        if (fechaInicio != null && fechaFin != null && fechaInicio.after(fechaFin)) {
            throw new IllegalArgumentException("La fecha inicial no puede ser posterior a la fecha final.");
        }
    }

    public static void validarTipoServicio(String tipoServicio) {
        if (tipoServicio == null || tipoServicio.trim().isEmpty()) {
            return;
        }
        String t = tipoServicio.trim();
        if (!"Todos".equalsIgnoreCase(t) && !"Reservas".equalsIgnoreCase(t) && !"Bar".equalsIgnoreCase(t)) {
            throw new IllegalArgumentException("Tipo de servicio inválido. Valores permitidos: Todos, Reservas, Bar.");
        }
    }
}
