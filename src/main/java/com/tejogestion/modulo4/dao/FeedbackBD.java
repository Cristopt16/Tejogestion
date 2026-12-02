package com.tejogestion.modulo4.dao;

import com.tejogestion.config.DriverSQL;
import com.tejogestion.modulo4.modelo.EncuestaSatisfaccion;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para registro y consulta de encuestas de satisfacción del cliente.
 */
public class FeedbackBD {

    public Integer insertarEncuestaSatisfaccion(EncuestaSatisfaccion e) throws SQLException {
        String sqlBuscarCli = "SELECT id_cliente FROM CLIENTE WHERE documento = ? LIMIT 1";
        String sqlInsert = "INSERT INTO ENCUESTA_SATISFACCION (ref_cliente, ref_usuario, documento_cliente, calificacion, comentario) " +
                           "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DriverSQL.getConnection()) {
            Integer refCliente = e.getRefCliente();
            String doc = e.getDocumentoCliente() != null ? e.getDocumentoCliente().trim() : null;
            if (refCliente == null && doc != null && !doc.isEmpty()) {
                try (PreparedStatement psB = con.prepareStatement(sqlBuscarCli)) {
                    psB.setString(1, doc);
                    try (ResultSet rs = psB.executeQuery()) {
                        if (rs.next()) {
                            refCliente = rs.getInt("id_cliente");
                        }
                    }
                }
            }

            try (PreparedStatement ps = con.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS)) {
                if (refCliente != null) ps.setInt(1, refCliente); else ps.setNull(1, Types.INTEGER);
                if (e.getRefUsuario() != null) ps.setInt(2, e.getRefUsuario()); else ps.setNull(2, Types.INTEGER);
                if (doc != null && !doc.isEmpty()) ps.setString(3, doc); else ps.setNull(3, Types.VARCHAR);
                ps.setInt(4, e.getCalificacion());
                if (e.getComentario() != null && !e.getComentario().trim().isEmpty()) {
                    ps.setString(5, e.getComentario().trim());
                } else {
                    ps.setNull(5, Types.VARCHAR);
                }
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (!rs.next()) throw new SQLException("Error al guardar encuesta de satisfacción.");
                    e.setIdEncuesta(rs.getInt(1));
                    e.setRefCliente(refCliente);
                    return e.getIdEncuesta();
                }
            }
        }
    }

    public List<EncuestaSatisfaccion> consultarEncuestas() throws SQLException {
        String sql = "SELECT es.*, COALESCE(c.nombre_completo, c.nombre, 'Anónimo') AS nombre_cliente " +
                     "FROM ENCUESTA_SATISFACCION es LEFT JOIN CLIENTE c ON es.ref_cliente = c.id_cliente " +
                     "ORDER BY es.fecha_hora DESC, es.id_encuesta DESC";
        List<EncuestaSatisfaccion> lista = new ArrayList<>();
        try (Connection con = DriverSQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                EncuestaSatisfaccion e = new EncuestaSatisfaccion();
                e.setIdEncuesta(rs.getInt("id_encuesta"));
                int refC = rs.getInt("ref_cliente");
                e.setRefCliente(rs.wasNull() ? null : refC);
                int refU = rs.getInt("ref_usuario");
                e.setRefUsuario(rs.wasNull() ? null : refU);
                e.setDocumentoCliente(rs.getString("documento_cliente"));
                e.setCalificacion(rs.getInt("calificacion"));
                e.setComentario(rs.getString("comentario"));
                e.setFechaHora(rs.getTimestamp("fecha_hora"));
                e.setNombreCliente(rs.getString("nombre_cliente"));
                lista.add(e);
            }
        }
        return lista;
    }

    public double obtenerPromedioSatisfaccion() throws SQLException {
        String sql = "SELECT COALESCE(AVG(calificacion), 0.0) FROM ENCUESTA_SATISFACCION";
        try (Connection con = DriverSQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getDouble(1) : 0.0;
        }
    }
}
