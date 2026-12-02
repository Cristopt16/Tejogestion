package com.tejogestion.modulo4.controlador;

import com.tejogestion.modulo4.dao.ClienteBD;
import com.tejogestion.modulo4.modelo.Cliente;
import com.tejogestion.modulo4.modelo.HistorialCliente;
import com.tejogestion.modulo4.validacion.ValidacionBusqueda;
import com.tejogestion.modulo4.validacion.ValidacionCliente;
import com.tejogestion.modulo4.validacion.ValidacionConsulta;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

/**
 * Controlador para gestión de perfiles de clientes e historial consolidado.
 */
public class ControladorCliente {
    private final ClienteBD clienteBD = new ClienteBD();

    public Integer crearCliente(Cliente c) throws SQLException {
        ValidacionCliente.validarClienteNuevo(c);
        if (clienteBD.existeDocumentoCliente(c.getDocumento())) {
            throw new IllegalArgumentException("Ya existe un cliente registrado con el documento '" + c.getDocumento().trim() + "'.");
        }
        return clienteBD.insertarClienteNuevo(c);
    }

    public boolean actualizarCliente(Cliente c) throws SQLException {
        ValidacionCliente.validarActualizacionCliente(c);
        if (clienteBD.existeDocumentoEnOtroCliente(c.getDocumento(), c.getIdCliente())) {
            throw new IllegalArgumentException("Otro cliente ya está registrado con el documento '" + c.getDocumento().trim() + "'.");
        }
        return clienteBD.actualizarPerfilCliente(c);
    }

    public Cliente buscarCliente(String criterio) throws SQLException {
        ValidacionBusqueda.validarCriterioBusqueda(criterio);
        return clienteBD.consultarPerfilYSaldo(criterio);
    }

    public Cliente obtenerClientePorId(int idCliente) throws SQLException {
        return clienteBD.obtenerClientePorId(idCliente);
    }

    public List<Cliente> listarClientes(String filtro) throws SQLException {
        return clienteBD.listarClientes(filtro);
    }

    public HistorialCliente consultarHistorial(String criterio, Date fechaInicio, Date fechaFin, String tipoServicio) throws SQLException {
        ValidacionBusqueda.validarCriterioBusqueda(criterio);
        ValidacionConsulta.validarRangoFechas(fechaInicio, fechaFin);
        ValidacionConsulta.validarTipoServicio(tipoServicio);

        Cliente cliente = clienteBD.consultarPerfilYSaldo(criterio);
        if (cliente == null) {
            return null;
        }
        return clienteBD.consultarHistorialConsolidado(cliente.getIdCliente(), fechaInicio, fechaFin, tipoServicio);
    }

    public HistorialCliente consultarHistorialPorId(int idCliente, Date fechaInicio, Date fechaFin, String tipoServicio) throws SQLException {
        ValidacionConsulta.validarRangoFechas(fechaInicio, fechaFin);
        ValidacionConsulta.validarTipoServicio(tipoServicio);
        return clienteBD.consultarHistorialConsolidado(idCliente, fechaInicio, fechaFin, tipoServicio);
    }
}
