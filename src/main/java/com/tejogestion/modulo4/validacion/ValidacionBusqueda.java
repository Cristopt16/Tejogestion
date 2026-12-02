package com.tejogestion.modulo4.validacion;

/**
 * Validaciones para criterios de búsqueda de clientes.
 */
public class ValidacionBusqueda {

    public static void validarCriterioBusqueda(String criterio) {
        if (criterio == null || criterio.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingrese un documento o nombre para realizar la búsqueda.");
        }
    }
}
