package com.tejogestion.modulo4.dao;

import com.tejogestion.config.DriverSQL;
import com.tejogestion.modulo4.modelo.Cliente;
import com.tejogestion.modulo4.modelo.HistorialCliente;
import com.tejogestion.modulo4.modelo.HistorialCliente.RegistroActividad;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * DAO para gestión de perfiles de clientes y consulta consolidada de su historial.
 */
public class ClienteBD {

    public boolean existeDocumentoCliente(String documento) throws SQLException {
        String sql = "SELECT COUNT(*) FROM CLIENTE WHERE documento = ?";
        try (Connection con = DriverSQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, documento.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public boolean existeDocumentoEnOtroCliente(String documento, int idClienteExcluir) throws SQLException {
        String sql = "SELECT COUNT(*) FROM CLIENTE WHERE documento = ? AND id_cliente <> ?";
        try (Connection con = DriverSQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, documento.trim());
            ps.setInt(2, idClienteExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public Integer insertarClienteNuevo(Cliente c) throws SQLException {
        String sqlCli = "INSERT INTO CLIENTE (documento, nombre, apellido, nombre_completo, telefono, correo, puntos_acumulados, estado) " +
                        "VALUES (?, ?, ?, ?, ?, ?, 0, 'ACTIVO')";
        String sqlHist = "INSERT INTO HISTORIAL_CLIENTE (ref_cliente, total_visitas, consumo_acumulado, ultima_visita) " +
                         "VALUES (?, 0, 0.00, NULL)";

        Connection con = null;
        try {
            con = DriverSQL.getConnection();
            con.setAutoCommit(false);

            int idGenerado;
            try (PreparedStatement ps = con.prepareStatement(sqlCli, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, c.getDocumento().trim());
                ps.setString(2, c.getNombre() != null ? c.getNombre().trim() : c.getNombreCompleto().trim());
                if (c.getApellido() != null && !c.getApellido().trim().isEmpty()) {
                    ps.setString(3, c.getApellido().trim());
                } else {
                    ps.setNull(3, Types.VARCHAR);
                }
                ps.setString(4, c.getNombreCompleto().trim());
                ps.setString(5, c.getTelefono().trim());
                if (c.getCorreo() != null && !c.getCorreo().trim().isEmpty()) {
                    ps.setString(6, c.getCorreo().trim());
                } else {
                    ps.setNull(6, Types.VARCHAR);
                }
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (!rs.next()) {
                        throw new SQLException("No se generó ID para el cliente.");
                    }
                    idGenerado = rs.getInt(1);
                }
            }

            try (PreparedStatement psH = con.prepareStatement(sqlHist)) {
                psH.setInt(1, idGenerado);
                psH.executeUpdate();
            }

            con.commit();
            c.setIdCliente(idGenerado);
            c.setPuntosAcumulados(0);
            c.setEstado("ACTIVO");
            return idGenerado;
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

    public boolean actualizarPerfilCliente(Cliente c) throws SQLException {
        String sql = "UPDATE CLIENTE SET documento = ?, nombre = ?, apellido = ?, nombre_completo = ?, " +
                     "telefono = ?, correo = ?, estado = ? WHERE id_cliente = ?";
        try (Connection con = DriverSQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getDocumento().trim());
            ps.setString(2, c.getNombre() != null ? c.getNombre().trim() : c.getNombreCompleto().trim());
            if (c.getApellido() != null && !c.getApellido().trim().isEmpty()) {
                ps.setString(3, c.getApellido().trim());
            } else {
                ps.setNull(3, Types.VARCHAR);
            }
            ps.setString(4, c.getNombreCompleto().trim());
            ps.setString(5, c.getTelefono().trim());
            if (c.getCorreo() != null && !c.getCorreo().trim().isEmpty()) {
                ps.setString(6, c.getCorreo().trim());
            } else {
                ps.setNull(6, Types.VARCHAR);
            }
            ps.setString(7, c.getEstado().toUpperCase());
            ps.setInt(8, c.getIdCliente());
            return ps.executeUpdate() > 0;
        }
    }

    public Cliente obtenerClientePorId(int idCliente) throws SQLException {
        String sql = "SELECT * FROM CLIENTE WHERE id_cliente = ?";
        try (Connection con = DriverSQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapCliente(rs) : null;
            }
        }
    }

    public Cliente consultarPerfilYSaldo(String criterio) throws SQLException {
        if (criterio == null || criterio.trim().isEmpty()) {
            return null;
        }
        String term = criterio.trim();
        String sqlExacto = "SELECT * FROM CLIENTE WHERE documento = ? LIMIT 1";
        try (Connection con = DriverSQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sqlExacto)) {
            ps.setString(1, term);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapCliente(rs);
                }
            }

            String sqlLike = "SELECT * FROM CLIENTE WHERE LOWER(COALESCE(documento, '')) LIKE LOWER(?) " +
                             "OR LOWER(COALESCE(nombre_completo, CONCAT(nombre, ' ', COALESCE(apellido, '')))) LIKE LOWER(?) " +
                             "ORDER BY id_cliente ASC LIMIT 1";
            try (PreparedStatement psL = con.prepareStatement(sqlLike)) {
                String pat = "%" + term + "%";
                psL.setString(1, pat);
                psL.setString(2, pat);
                try (ResultSet rsL = psL.executeQuery()) {
                    return rsL.next() ? mapCliente(rsL) : null;
                }
            }
        }
    }

    public List<Cliente> listarClientes(String filtro) throws SQLException {
        StringBuilder sb = new StringBuilder("SELECT * FROM CLIENTE ");
        List<Object> params = new ArrayList<>();
        if (filtro != null && !filtro.trim().isEmpty()) {
            sb.append("WHERE LOWER(COALESCE(documento, '')) LIKE LOWER(?) " +
                      "OR LOWER(COALESCE(nombre_completo, CONCAT(nombre, ' ', COALESCE(apellido, '')))) LIKE LOWER(?) ");
            String pat = "%" + filtro.trim() + "%";
            params.add(pat);
            params.add(pat);
        }
        sb.append("ORDER BY id_cliente DESC");

        List<Cliente> lista = new ArrayList<>();
        try (Connection con = DriverSQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sb.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapCliente(rs));
                }
            }
        }
        return lista;
    }

    public HistorialCliente consultarHistorialConsolidado(int idCliente, Date fechaInicio, Date fechaFin, String tipoServicio) throws SQLException {
        Cliente cliente = obtenerClientePorId(idCliente);
        if (cliente == null) {
            return null;
        }

        HistorialCliente historial = new HistorialCliente();
        historial.setCliente(cliente);
        historial.setRefCliente(idCliente);

        String sqlResumen = "SELECT * FROM HISTORIAL_CLIENTE WHERE ref_cliente = ?";
        try (Connection con = DriverSQL.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement(sqlResumen)) {
                ps.setInt(1, idCliente);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        historial.setIdHistorial(rs.getInt("id_historial"));
                        historial.setTotalVisitas(rs.getInt("total_visitas"));
                        historial.setConsumoAcumulado(rs.getBigDecimal("consumo_acumulado"));
                        historial.setUltimaVisita(rs.getTimestamp("ultima_visita"));
                        historial.setFechaActualizacion(rs.getTimestamp("fecha_actualizacion"));
                    }
                }
            }

            List<RegistroActividad> registros = new ArrayList<>();
            boolean incluirReservas = tipoServicio == null || "Todos".equalsIgnoreCase(tipoServicio)
                    || "Reservas".equalsIgnoreCase(tipoServicio);
            boolean incluirBar = tipoServicio == null || "Todos".equalsIgnoreCase(tipoServicio)
                    || "Bar".equalsIgnoreCase(tipoServicio);

            if (incluirReservas) {
                StringBuilder sqlRes = new StringBuilder(
                    "SELECT r.id_reserva, r.fecha, r.hora_inicio, r.hora_fin, r.estado, c.nombre AS nombre_cancha " +
                    "FROM RESERVA r INNER JOIN CANCHA c ON r.id_cancha = c.id_cancha " +
                    "WHERE r.id_cliente = ? "
                );
                if (fechaInicio != null) sqlRes.append("AND r.fecha >= ? ");
                if (fechaFin != null) sqlRes.append("AND r.fecha <= ? ");

                try (PreparedStatement ps = con.prepareStatement(sqlRes.toString())) {
                    int idx = 1;
                    ps.setInt(idx++, idCliente);
                    if (fechaInicio != null) ps.setDate(idx++, fechaInicio);
                    if (fechaFin != null) ps.setDate(idx++, fechaFin);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            Date f = rs.getDate("fecha");
                            Time hi = rs.getTime("hora_inicio");
                            Timestamp ts = Timestamp.valueOf(f.toLocalDate().atTime(hi.toLocalTime()));
                            String desc = String.format("Reserva #%d - %s (%s a %s)",
                                    rs.getInt("id_reserva"), rs.getString("nombre_cancha"),
                                    rs.getTime("hora_inicio"), rs.getTime("hora_fin"));
                            registros.add(new RegistroActividad(ts, "Reservas", desc, BigDecimal.ZERO, 0, rs.getString("estado")));
                        }
                    }
                }
            }

            if (incluirBar) {
                StringBuilder sqlVent = new StringBuilder(
                    "SELECT v.id_venta, v.fecha_hora, v.total, v.estado, cv.numero_comprobante " +
                    "FROM VENTA v LEFT JOIN COMPROBANTE_VENTA cv ON v.id_venta = cv.ref_venta " +
                    "WHERE v.ref_cliente = ? "
                );
                if (fechaInicio != null) sqlVent.append("AND DATE(v.fecha_hora) >= ? ");
                if (fechaFin != null) sqlVent.append("AND DATE(v.fecha_hora) <= ? ");

                try (PreparedStatement ps = con.prepareStatement(sqlVent.toString())) {
                    int idx = 1;
                    ps.setInt(idx++, idCliente);
                    if (fechaInicio != null) ps.setDate(idx++, fechaInicio);
                    if (fechaFin != null) ps.setDate(idx++, fechaFin);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            String comp = rs.getString("numero_comprobante");
                            String desc = "Compra Bar Venta #" + rs.getInt("id_venta")
                                    + (comp != null ? " (" + comp + ")" : "");
                            registros.add(new RegistroActividad(rs.getTimestamp("fecha_hora"), "Bar", desc,
                                    rs.getBigDecimal("total"), 0, rs.getString("estado")));
                        }
                    }
                }
            }

            StringBuilder sqlMp = new StringBuilder(
                "SELECT mp.*, b.nombre AS nombre_beneficio FROM MOVIMIENTO_PUNTOS mp " +
                "LEFT JOIN BENEFICIO b ON mp.ref_beneficio = b.id_beneficio " +
                "WHERE mp.ref_cliente = ? "
            );
            if ("Reservas".equalsIgnoreCase(tipoServicio)) {
                sqlMp.append("AND mp.ref_reserva IS NOT NULL ");
            } else if ("Bar".equalsIgnoreCase(tipoServicio)) {
                sqlMp.append("AND mp.ref_venta IS NOT NULL ");
            }
            if (fechaInicio != null) sqlMp.append("AND DATE(mp.fecha_hora) >= ? ");
            if (fechaFin != null) sqlMp.append("AND DATE(mp.fecha_hora) <= ? ");

            try (PreparedStatement ps = con.prepareStatement(sqlMp.toString())) {
                int idx = 1;
                ps.setInt(idx++, idCliente);
                if (fechaInicio != null) ps.setDate(idx++, fechaInicio);
                if (fechaFin != null) ps.setDate(idx++, fechaFin);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String tipoMov = rs.getString("tipo_movimiento");
                        int pts = rs.getInt("puntos");
                        int ptsSigno = "REDENCION".equalsIgnoreCase(tipoMov) ? -pts : pts;
                        String serv = rs.getObject("ref_reserva") != null ? "Reservas"
                                : (rs.getObject("ref_venta") != null ? "Bar" : "Fidelizacion");
                        String desc = rs.getString("descripcion");
                        if (desc == null || desc.trim().isEmpty()) {
                            desc = "REDENCION".equalsIgnoreCase(tipoMov)
                                    ? "Canje: " + (rs.getString("nombre_beneficio") != null ? rs.getString("nombre_beneficio") : "Beneficio")
                                    : "Acreditación de puntos";
                        }
                        registros.add(new RegistroActividad(
                                rs.getTimestamp("fecha_hora"),
                                serv,
                                desc,
                                rs.getBigDecimal("monto_asociado"),
                                ptsSigno,
                                tipoMov
                        ));
                    }
                }
            }

            registros.sort(Comparator.comparing(RegistroActividad::getFechaHora,
                    Comparator.nullsLast(Comparator.reverseOrder())));
            historial.setRegistros(registros);
        }
        return historial;
    }

    private Cliente mapCliente(ResultSet rs) throws SQLException {
        Cliente c = new Cliente();
        c.setIdCliente(rs.getInt("id_cliente"));
        c.setDocumento(rs.getString("documento"));
        c.setNombre(rs.getString("nombre"));
        c.setApellido(rs.getString("apellido"));
        String nomComp = rs.getString("nombre_completo");
        if (nomComp == null || nomComp.trim().isEmpty()) {
            String n = c.getNombre() != null ? c.getNombre() : "";
            String a = c.getApellido() != null ? " " + c.getApellido() : "";
            nomComp = (n + a).trim();
        }
        c.setNombreCompleto(nomComp);
        c.setTelefono(rs.getString("telefono"));
        c.setCorreo(rs.getString("correo"));
        c.setPuntosAcumulados(rs.getInt("puntos_acumulados"));
        c.setEstado(rs.getString("estado"));
        c.setFechaRegistro(rs.getTimestamp("fecha_registro"));
        return c;
    }
}
