package com.tejogestion.modulo4.validacion;

import com.tejogestion.modulo4.modelo.EncuestaSatisfaccion;

/**
 * Validaciones para registro de encuestas de satisfacción.
 */
public class ValidacionFeedback {

    public static void validarEncuesta(EncuestaSatisfaccion e) {
        if (e == null) {
            throw new IllegalArgumentException("Los datos de la encuesta son obligatorios.");
        }
        if (e.getCalificacion() < 1 || e.getCalificacion() > 5) {
            throw new IllegalArgumentException("La calificación debe estar en el rango obligatorio de 1 a 5.");
        }
        if (e.getComentario() != null && e.getComentario().length() > 300) {
            throw new IllegalArgumentException("El comentario no puede exceder los 300 caracteres (actual: "
                    + e.getComentario().length() + ").");
        }
    }
}
