package com.tejogestion.modulo4.controlador;

import com.tejogestion.modulo4.dao.FeedbackBD;
import com.tejogestion.modulo4.modelo.EncuestaSatisfaccion;
import com.tejogestion.modulo4.validacion.ValidacionFeedback;
import java.sql.SQLException;
import java.util.List;

/**
 * Controlador para registro y análisis de encuestas de satisfacción.
 */
public class ControladorFeedback {
    private final FeedbackBD feedbackBD = new FeedbackBD();

    public Integer registrarEncuesta(EncuestaSatisfaccion e) throws SQLException {
        ValidacionFeedback.validarEncuesta(e);
        return feedbackBD.insertarEncuestaSatisfaccion(e);
    }

    public List<EncuestaSatisfaccion> listarEncuestas() throws SQLException {
        return feedbackBD.consultarEncuestas();
    }

    public double obtenerPromedioSatisfaccion() throws SQLException {
        return feedbackBD.obtenerPromedioSatisfaccion();
    }
}
