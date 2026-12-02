package com.tejogestion.modulo4.validacion;

import java.math.BigDecimal;

/**
 * Validaciones para acreditación de puntos por consumos o reservas.
 */
public class ValidacionPuntos {

    public static void validarAcreditacion(Integer idCliente, BigDecimal monto) {
        if (idCliente == null || idCliente <= 0) {
            throw new IllegalArgumentException("Debe asociar un cliente registrado para acreditar puntos.");
        }
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El monto de la operación debe ser mayor a $0.");
        }
    }
}
