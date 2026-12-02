package com.tejogestion.modulo4.validacion;

import com.tejogestion.modulo4.modelo.Beneficio;
import com.tejogestion.modulo4.modelo.ConfigFidelizacion;
import java.math.BigDecimal;

/**
 * Validaciones de configuración de beneficios y reglas de puntos (rol Administrador).
 */
public class ValidacionConfiguracion {

    public static void validarBeneficio(Beneficio b) {
        if (b == null) {
            throw new IllegalArgumentException("Los datos del beneficio son obligatorios.");
        }
        if (b.getNombre() == null || b.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del beneficio es obligatorio.");
        }
        if (b.getPuntosRequeridos() <= 0) {
            throw new IllegalArgumentException("Los puntos requeridos del beneficio deben ser mayores a 0.");
        }
    }

    public static void validarConfigFidelizacion(ConfigFidelizacion cfg) {
        if (cfg == null) {
            throw new IllegalArgumentException("La configuración de fidelización es obligatoria.");
        }
        if (cfg.getNombreRegla() == null || cfg.getNombreRegla().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la regla de puntos es obligatorio.");
        }
        if (cfg.getValorPuntoCop() == null || cfg.getValorPuntoCop().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El valor en COP por unidad de puntos debe ser mayor a $0.");
        }
        if (cfg.getPuntosPorUnidad() < 1) {
            throw new IllegalArgumentException("Los puntos otorgados por unidad deben ser mayores o iguales a 1.");
        }
    }
}
