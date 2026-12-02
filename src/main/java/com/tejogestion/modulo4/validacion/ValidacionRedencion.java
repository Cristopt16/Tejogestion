package com.tejogestion.modulo4.validacion;

import com.tejogestion.modulo4.modelo.Beneficio;
import com.tejogestion.modulo4.modelo.Cliente;

/**
 * Validaciones para redención de puntos por beneficios del catálogo.
 */
public class ValidacionRedencion {

    public static void validarRedencion(Cliente cliente, Beneficio beneficio) {
        if (cliente == null || cliente.getIdCliente() == null) {
            throw new IllegalArgumentException("Cliente no encontrado para realizar el canje.");
        }
        if (!"ACTIVO".equalsIgnoreCase(cliente.getEstado())) {
            throw new IllegalStateException("El cliente se encuentra inactivo y no puede redimir puntos.");
        }
        if (beneficio == null || beneficio.getIdBeneficio() == null) {
            throw new IllegalArgumentException("Debe seleccionar un beneficio válido.");
        }
        if (!beneficio.isActivo()) {
            throw new IllegalStateException("El beneficio seleccionado no se encuentra activo.");
        }
        if (cliente.getPuntosAcumulados() < beneficio.getPuntosRequeridos()) {
            int faltantes = beneficio.getPuntosRequeridos() - cliente.getPuntosAcumulados();
            throw new IllegalStateException("Puntos insuficientes para canjear '" + beneficio.getNombre()
                    + "'. Saldo actual: " + cliente.getPuntosAcumulados()
                    + ", requeridos: " + beneficio.getPuntosRequeridos()
                    + " (faltan " + faltantes + " puntos).");
        }
    }
}
