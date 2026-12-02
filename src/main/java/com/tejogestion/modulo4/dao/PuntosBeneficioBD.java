package com.tejogestion.modulo4.dao;

import com.tejogestion.config.DriverSQL;
import com.tejogestion.modulo4.modelo.Beneficio;
import com.tejogestion.modulo4.modelo.Cliente;
import com.tejogestion.modulo4.modelo.ConfigFidelizacion;
import com.tejogestion.modulo4.modelo.MovimientoPuntos;
import com.tejogestion.modulo4.validacion.ValidacionRedencion;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO transaccional para acumulación de puntos, redención de beneficios y configuración.
 */
public class PuntosBeneficioBD {

    public ConfigFidelizacion obtenerConfiguracionActiva() throws SQLException {
        String sql = "SELECT * FROM CONFIG_FIDELIZACION WHERE activa = TRUE ORDER BY id_config DESC LIMIT 1";
        try (Connection con = DriverSQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                ConfigFidelizacion cfg = new ConfigFidelizacion();
                cfg.setIdConfig(rs.getInt("id_config"));
                cfg.setNombreRegla(rs.getString("nombre_regla"));
                cfg.setValorPuntoCop(rs.getBigDecimal("valor_punto_cop"));
                cfg.setPuntosPorUnidad(rs.getInt("puntos_por_unidad"));
                cfg.setActiva(rs.getBoolean("activa"));
                cfg.setFechaActualizacion(rs.getTimestamp("fecha_actualizacion"));
                return cfg;
            }
        }
        return new ConfigFidelizacion();
    }

    public boolean actualizarConfiguracion(ConfigFidelizacion cfg) throws SQLException {
        String sqlDesactivar = "UPDATE CONFIG_FIDELIZACION SET activa = FALSE WHERE activa = TRUE";
        String sqlUpd = "UPDATE CONFIG_FIDELIZACION SET nombre_regla = ?, valor_punto_cop = ?, puntos_por_unidad = ?, activa = TRUE WHERE id_config = ?";
        String sqlIns = "INSERT INTO CONFIG_FIDELIZACION (nombre_regla, valor_punto_cop, puntos_por_unidad, activa) VALUES (?, ?, ?, TRUE)";

        Connection con = null;
        try {
            con = DriverSQL.getConnection();
            con.setAutoCommit(false);

            if (cfg.getIdConfig() != null && cfg.getIdConfig() > 0) {
                try (PreparedStatement psU = con.prepareStatement(sqlUpd)) {
                    psU.setString(1, cfg.getNombreRegla().trim());
                    psU.setBigDecimal(2, cfg.getValorPuntoCop());
                    psU.setInt(3, cfg.getPuntosPorUnidad());
                    psU.setInt(4, cfg.getIdConfig());
                    if (psU.executeUpdate() > 0) {
                        con.commit();
                        return true;
                    }
                }
            }

            try (PreparedStatement psD = con.prepareStatement(sqlDesactivar)) {
                psD.executeUpdate();
            }
            try (PreparedStatement psI = con.prepareStatement(sqlIns, Statement.RETURN_GENERATED_KEYS)) {
                psI.setString(1, cfg.getNombreRegla().trim());
                psI.setBigDecimal(2, cfg.getValorPuntoCop());
                psI.setInt(3, cfg.getPuntosPorUnidad());
                psI.executeUpdate();
                try (ResultSet rs = psI.getGeneratedKeys()) {
                    if (rs.next()) cfg.setIdConfig(rs.getInt(1));
                }
            }

            con.commit();
            return true;
        } catch (SQLException e) {
            if (con != null) con.rollback();
            throw e;
        } finally {
            if (con != null) {
                con.setAutoCommit(true);
                con.close();
            }
        }
    }

    public MovimientoPuntos acreditarPuntosTransaccion(int idCliente, Integer idUsuario, Integer idVenta,
                                                       Integer idReserva, BigDecimal monto, int puntos,
                                                       String descripcion) throws SQLException {
        String sqlLockCli = "SELECT id_cliente, nombre_completo, nombre, apellido, puntos_acumulados, estado " +
                            "FROM CLIENTE WHERE id_cliente = ? FOR UPDATE";
        String sqlUpdCli = "UPDATE CLIENTE SET puntos_acumulados = puntos_acumulados + ? WHERE id_cliente = ?";
        String sqlEnsureHist = "INSERT IGNORE INTO HISTORIAL_CLIENTE (ref_cliente, total_visitas, consumo_acumulado) VALUES (?, 0, 0.00)";
        String sqlUpdHist = "UPDATE HISTORIAL_CLIENTE SET total_visitas = total_visitas + 1, " +
                            "consumo_acumulado = consumo_acumulado + ?, ultima_visita = NOW() WHERE ref_cliente = ?";
        String sqlInsMov = "INSERT INTO MOVIMIENTO_PUNTOS (ref_cliente, ref_usuario, ref_venta, ref_reserva, " +
                           "tipo_movimiento, puntos, monto_asociado, descripcion, codigo_comprobante) " +
                           "VALUES (?, ?, ?, ?, 'ACUMULACION', ?, ?, ?, ?)";

        Connection con = null;
        try {
            con = DriverSQL.getConnection();
            con.setAutoCommit(false);

            int saldoActual;
            String nombreCliente;
            try (PreparedStatement psL = con.prepareStatement(sqlLockCli)) {
                psL.setInt(1, idCliente);
                try (ResultSet rs = psL.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("El cliente especificado no existe.");
                    }
                    if (!"ACTIVO".equalsIgnoreCase(rs.getString("estado"))) {
                        throw new IllegalStateException("El cliente se encuentra inactivo y no puede acumular puntos.");
                    }
                    saldoActual = rs.getInt("puntos_acumulados");
                    nombreCliente = rs.getString("nombre_completo");
                    if (nombreCliente == null || nombreCliente.trim().isEmpty()) {
                        nombreCliente = rs.getString("nombre");
                    }
                }
            }

            try (PreparedStatement psU = con.prepareStatement(sqlUpdCli)) {
                psU.setInt(1, puntos);
                psU.setInt(2, idCliente);
                psU.executeUpdate();
            }

            try (PreparedStatement psEH = con.prepareStatement(sqlEnsureHist)) {
                psEH.setInt(1, idCliente);
                psEH.executeUpdate();
            }
            try (PreparedStatement psUH = con.prepareStatement(sqlUpdHist)) {
                psUH.setBigDecimal(1, monto);
                psUH.setInt(2, idCliente);
                psUH.executeUpdate();
            }

            String codigo = "ACU-" + System.currentTimeMillis() % 1000000;
            MovimientoPuntos mov = new MovimientoPuntos();
            mov.setRefCliente(idCliente);
            mov.setRefUsuario(idUsuario);
            mov.setRefVenta(idVenta);
            mov.setRefReserva(idReserva);
            mov.setTipoMovimiento(MovimientoPuntos.TIPO_ACUMULACION);
            mov.setPuntos(puntos);
            mov.setMontoAsociado(monto);
            mov.setDescripcion(descripcion);
            mov.setCodigoComprobante(codigo);
            mov.setNombreCliente(nombreCliente);
            mov.setSaldoResultante(saldoActual + puntos);

            try (PreparedStatement psM = con.prepareStatement(sqlInsMov, Statement.RETURN_GENERATED_KEYS)) {
                psM.setInt(1, idCliente);
                if (idUsuario != null) psM.setInt(2, idUsuario); else psM.setNull(2, Types.INTEGER);
                if (idVenta != null) psM.setInt(3, idVenta); else psM.setNull(3, Types.INTEGER);
                if (idReserva != null) psM.setInt(4, idReserva); else psM.setNull(4, Types.INTEGER);
                psM.setInt(5, puntos);
                psM.setBigDecimal(6, monto);
                psM.setString(7, descripcion);
                psM.setString(8, codigo);
                psM.executeUpdate();
                try (ResultSet rs = psM.getGeneratedKeys()) {
                    if (rs.next()) mov.setIdMovimiento(rs.getInt(1));
                }
            }

            con.commit();
            return mov;
        } catch (Exception e) {
            if (con != null) con.rollback();
            if (e instanceof SQLException) throw (SQLException) e;
            if (e instanceof RuntimeException) throw (RuntimeException) e;
            throw new RuntimeException(e.getMessage(), e);
        } finally {
            if (con != null) {
                con.setAutoCommit(true);
                con.close();
            }
        }
    }

    public MovimientoPuntos validarSaldoYRedimir(int idCliente, int idBeneficio, Integer idUsuario) throws SQLException {
        String sqlLockCli = "SELECT id_cliente, documento, nombre, apellido, nombre_completo, telefono, correo, puntos_acumulados, estado " +
                            "FROM CLIENTE WHERE id_cliente = ? FOR UPDATE";
        String sqlBen = "SELECT * FROM BENEFICIO WHERE id_beneficio = ? FOR UPDATE";
        String sqlUpdCli = "UPDATE CLIENTE SET puntos_acumulados = puntos_acumulados - ? WHERE id_cliente = ?";
        String sqlInsMov = "INSERT INTO MOVIMIENTO_PUNTOS (ref_cliente, ref_usuario, ref_beneficio, tipo_movimiento, " +
                           "puntos, monto_asociado, descripcion, codigo_comprobante) VALUES (?, ?, ?, 'REDENCION', ?, 0.00, ?, ?)";

        Connection con = null;
        try {
            con = DriverSQL.getConnection();
            con.setAutoCommit(false);

            Cliente cli = null;
            try (PreparedStatement psC = con.prepareStatement(sqlLockCli)) {
                psC.setInt(1, idCliente);
                try (ResultSet rs = psC.executeQuery()) {
                    if (rs.next()) {
                        cli = new Cliente();
                        cli.setIdCliente(rs.getInt("id_cliente"));
                        cli.setDocumento(rs.getString("documento"));
                        cli.setNombre(rs.getString("nombre"));
                        cli.setApellido(rs.getString("apellido"));
                        String nc = rs.getString("nombre_completo");
                        if (nc != null && !nc.trim().isEmpty()) cli.setNombreCompleto(nc);
                        cli.setTelefono(rs.getString("telefono"));
                        cli.setCorreo(rs.getString("correo"));
                        cli.setPuntosAcumulados(rs.getInt("puntos_acumulados"));
                        cli.setEstado(rs.getString("estado"));
                    }
                }
            }

            Beneficio ben = null;
            try (PreparedStatement psB = con.prepareStatement(sqlBen)) {
                psB.setInt(1, idBeneficio);
                try (ResultSet rs = psB.executeQuery()) {
                    if (rs.next()) {
                        ben = mapBeneficio(rs);
                    }
                }
            }

            ValidacionRedencion.validarRedencion(cli, ben);

            try (PreparedStatement psU = con.prepareStatement(sqlUpdCli)) {
                psU.setInt(1, ben.getPuntosRequeridos());
                psU.setInt(2, cli.getIdCliente());
                psU.executeUpdate();
            }

            String codigo = String.format("CANJE-%d-%04d", cli.getIdCliente(), System.currentTimeMillis() % 10000);
            String desc = "Canje de beneficio: " + ben.getNombre();
            MovimientoPuntos mov = new MovimientoPuntos();
            mov.setRefCliente(cli.getIdCliente());
            mov.setRefUsuario(idUsuario);
            mov.setRefBeneficio(ben.getIdBeneficio());
            mov.setTipoMovimiento(MovimientoPuntos.TIPO_REDENCION);
            mov.setPuntos(ben.getPuntosRequeridos());
            mov.setMontoAsociado(BigDecimal.ZERO);
            mov.setDescripcion(desc);
            mov.setCodigoComprobante(codigo);
            mov.setNombreCliente(cli.getNombreCompleto());
            mov.setNombreBeneficio(ben.getNombre());
            mov.setSaldoResultante(cli.getPuntosAcumulados() - ben.getPuntosRequeridos());

            try (PreparedStatement psM = con.prepareStatement(sqlInsMov, Statement.RETURN_GENERATED_KEYS)) {
                psM.setInt(1, cli.getIdCliente());
                if (idUsuario != null) psM.setInt(2, idUsuario); else psM.setNull(2, Types.INTEGER);
                psM.setInt(3, ben.getIdBeneficio());
                psM.setInt(4, ben.getPuntosRequeridos());
                psM.setString(5, desc);
                psM.setString(6, codigo);
                psM.executeUpdate();
                try (ResultSet rs = psM.getGeneratedKeys()) {
                    if (rs.next()) mov.setIdMovimiento(rs.getInt(1));
                }
            }

            con.commit();
            return mov;
        } catch (Exception e) {
            if (con != null) con.rollback();
            if (e instanceof SQLException) throw (SQLException) e;
            if (e instanceof RuntimeException) throw (RuntimeException) e;
            throw new RuntimeException(e.getMessage(), e);
        } finally {
            if (con != null) {
                con.setAutoCommit(true);
                con.close();
            }
        }
    }

    public List<Beneficio> consultarBeneficiosActivos() throws SQLException {
        return listarBeneficios(true);
    }

    public List<Beneficio> listarTodosBeneficios() throws SQLException {
        return listarBeneficios(false);
    }

    private List<Beneficio> listarBeneficios(boolean soloActivos) throws SQLException {
        String sql = soloActivos
                ? "SELECT * FROM BENEFICIO WHERE activo = TRUE ORDER BY puntos_requeridos ASC, nombre ASC"
                : "SELECT * FROM BENEFICIO ORDER BY activo DESC, puntos_requeridos ASC, nombre ASC";
        List<Beneficio> lista = new ArrayList<>();
        try (Connection con = DriverSQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapBeneficio(rs));
            }
        }
        return lista;
    }

    public Integer insertarOActualizarBeneficio(Beneficio b) throws SQLException {
        if (b.getIdBeneficio() == null || b.getIdBeneficio() <= 0) {
            String sql = "INSERT INTO BENEFICIO (nombre, descripcion, puntos_requeridos, activo) VALUES (?, ?, ?, ?)";
            try (Connection con = DriverSQL.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, b.getNombre().trim());
                if (b.getDescripcion() != null && !b.getDescripcion().trim().isEmpty()) {
                    ps.setString(2, b.getDescripcion().trim());
                } else {
                    ps.setNull(2, Types.VARCHAR);
                }
                ps.setInt(3, b.getPuntosRequeridos());
                ps.setBoolean(4, b.isActivo());
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (!rs.next()) throw new SQLException("Error al generar ID de beneficio.");
                    b.setIdBeneficio(rs.getInt(1));
                    return b.getIdBeneficio();
                }
            }
        } else {
            String sql = "UPDATE BENEFICIO SET nombre = ?, descripcion = ?, puntos_requeridos = ?, activo = ? WHERE id_beneficio = ?";
            try (Connection con = DriverSQL.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, b.getNombre().trim());
                if (b.getDescripcion() != null && !b.getDescripcion().trim().isEmpty()) {
                    ps.setString(2, b.getDescripcion().trim());
                } else {
                    ps.setNull(2, Types.VARCHAR);
                }
                ps.setInt(3, b.getPuntosRequeridos());
                ps.setBoolean(4, b.isActivo());
                ps.setInt(5, b.getIdBeneficio());
                ps.executeUpdate();
                return b.getIdBeneficio();
            }
        }
    }

    public List<String[]> listarVentasRecientes() throws SQLException {
        String sql = "SELECT v.id_venta, v.total, v.fecha_hora, COALESCE(c.nombre_completo, c.nombre, 'Sin cliente') AS cliente " +
                     "FROM VENTA v LEFT JOIN CLIENTE c ON v.ref_cliente = c.id_cliente " +
                     "WHERE v.estado <> 'Cancelada' ORDER BY v.id_venta DESC LIMIT 20";
        List<String[]> lista = new ArrayList<>();
        try (Connection con = DriverSQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new String[]{
                    String.valueOf(rs.getInt("id_venta")),
                    rs.getBigDecimal("total").toPlainString(),
                    rs.getString("cliente"),
                    String.valueOf(rs.getTimestamp("fecha_hora"))
                });
            }
        }
        return lista;
    }

    public List<String[]> listarReservasRecientes() throws SQLException {
        String sql = "SELECT r.id_reserva, r.fecha, r.hora_inicio, ch.nombre AS cancha, COALESCE(c.nombre_completo, c.nombre) AS cliente " +
                     "FROM RESERVA r INNER JOIN CANCHA ch ON r.id_cancha = ch.id_cancha " +
                     "INNER JOIN CLIENTE c ON r.id_cliente = c.id_cliente " +
                     "WHERE r.estado <> 'Cancelada' ORDER BY r.id_reserva DESC LIMIT 20";
        List<String[]> lista = new ArrayList<>();
        try (Connection con = DriverSQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new String[]{
                    String.valueOf(rs.getInt("id_reserva")),
                    rs.getString("cancha"),
                    rs.getDate("fecha") + " " + rs.getTime("hora_inicio"),
                    rs.getString("cliente")
                });
            }
        }
        return lista;
    }

    public List<MovimientoPuntos> listarMovimientosCliente(int idCliente) throws SQLException {
        String sql = "SELECT mp.*, b.nombre AS nombre_beneficio FROM MOVIMIENTO_PUNTOS mp " +
                     "LEFT JOIN BENEFICIO b ON mp.ref_beneficio = b.id_beneficio " +
                     "WHERE mp.ref_cliente = ? ORDER BY mp.fecha_hora DESC, mp.id_movimiento DESC";
        List<MovimientoPuntos> lista = new ArrayList<>();
        try (Connection con = DriverSQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    MovimientoPuntos m = new MovimientoPuntos();
                    m.setIdMovimiento(rs.getInt("id_movimiento"));
                    m.setRefCliente(rs.getInt("ref_cliente"));
                    int refU = rs.getInt("ref_usuario");
                    m.setRefUsuario(rs.wasNull() ? null : refU);
                    int refV = rs.getInt("ref_venta");
                    m.setRefVenta(rs.wasNull() ? null : refV);
                    int refR = rs.getInt("ref_reserva");
                    m.setRefReserva(rs.wasNull() ? null : refR);
                    int refB = rs.getInt("ref_beneficio");
                    m.setRefBeneficio(rs.wasNull() ? null : refB);
                    m.setTipoMovimiento(rs.getString("tipo_movimiento"));
                    m.setPuntos(rs.getInt("puntos"));
                    m.setMontoAsociado(rs.getBigDecimal("monto_asociado"));
                    m.setDescripcion(rs.getString("descripcion"));
                    m.setCodigoComprobante(rs.getString("codigo_comprobante"));
                    m.setFechaHora(rs.getTimestamp("fecha_hora"));
                    m.setNombreBeneficio(rs.getString("nombre_beneficio"));
                    lista.add(m);
                }
            }
        }
        return lista;
    }

    private Beneficio mapBeneficio(ResultSet rs) throws SQLException {
        Beneficio b = new Beneficio();
        b.setIdBeneficio(rs.getInt("id_beneficio"));
        b.setNombre(rs.getString("nombre"));
        b.setDescripcion(rs.getString("descripcion"));
        b.setPuntosRequeridos(rs.getInt("puntos_requeridos"));
        b.setActivo(rs.getBoolean("activo"));
        b.setFechaCreacion(rs.getTimestamp("fecha_creacion"));
        return b;
    }
}
