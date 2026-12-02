package com.tejogestion.modulo4.controlador;

import com.tejogestion.modulo4.dao.PuntosBeneficioBD;
import com.tejogestion.modulo4.modelo.Beneficio;
import com.tejogestion.modulo4.modelo.ConfigFidelizacion;
import com.tejogestion.modulo4.modelo.MovimientoPuntos;
import com.tejogestion.modulo4.validacion.ValidacionConfiguracion;
import com.tejogestion.modulo4.validacion.ValidacionPuntos;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * Controlador para acumulación y redención de puntos, beneficios y reglas de fidelización.
 */
public class ControladorPuntos {
    private final PuntosBeneficioBD puntosBD = new PuntosBeneficioBD();

    public ConfigFidelizacion obtenerConfiguracionActiva() throws SQLException {
        return puntosBD.obtenerConfiguracionActiva();
    }

    public boolean actualizarConfiguracion(ConfigFidelizacion cfg) throws SQLException {
        ValidacionConfiguracion.validarConfigFidelizacion(cfg);
        return puntosBD.actualizarConfiguracion(cfg);
    }

    /**
     * Calcula y acredita puntos según la regla activa de CONFIG_FIDELIZACION.
     * Retorna null si el monto no alcanza para otorgar al menos 1 punto.
     */
    public MovimientoPuntos acreditarPuntos(Integer idCliente, Integer idUsuario, Integer idVenta,
                                            Integer idReserva, BigDecimal monto, String descripcion) throws SQLException {
        ValidacionPuntos.validarAcreditacion(idCliente, monto);
        ConfigFidelizacion cfg = puntosBD.obtenerConfiguracionActiva();
        int puntos = cfg.calcularPuntos(monto);
        if (puntos <= 0) {
            return null;
        }
        String desc = (descripcion != null && !descripcion.trim().isEmpty())
                ? descripcion.trim()
                : "Acreditación por consumo $" + monto.toPlainString();
        return puntosBD.acreditarPuntosTransaccion(idCliente, idUsuario, idVenta, idReserva, monto, puntos, desc);
    }

    public MovimientoPuntos redimirBeneficio(int idCliente, int idBeneficio, Integer idUsuario) throws SQLException {
        return puntosBD.validarSaldoYRedimir(idCliente, idBeneficio, idUsuario);
    }

    public List<Beneficio> listarBeneficiosActivos() throws SQLException {
        return puntosBD.consultarBeneficiosActivos();
    }

    public List<Beneficio> listarTodosBeneficios() throws SQLException {
        return puntosBD.listarTodosBeneficios();
    }

    public Integer guardarBeneficio(Beneficio b) throws SQLException {
        ValidacionConfiguracion.validarBeneficio(b);
        return puntosBD.insertarOActualizarBeneficio(b);
    }

    public List<MovimientoPuntos> listarMovimientosCliente(int idCliente) throws SQLException {
        return puntosBD.listarMovimientosCliente(idCliente);
    }

    public List<String[]> listarVentasRecientes() throws SQLException {
        return puntosBD.listarVentasRecientes();
    }

    public List<String[]> listarReservasRecientes() throws SQLException {
        return puntosBD.listarReservasRecientes();
    }
}
