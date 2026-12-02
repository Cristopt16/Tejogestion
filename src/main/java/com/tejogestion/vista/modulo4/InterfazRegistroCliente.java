package com.tejogestion.vista.modulo4;

import com.tejogestion.modulo4.controlador.ControladorCliente;
import com.tejogestion.modulo4.modelo.Cliente;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Vista Swing para creación, búsqueda y actualización de perfiles de clientes (HU0401).
 */
public class InterfazRegistroCliente extends JPanel {
    private final ControladorCliente ctrlCliente = new ControladorCliente();
    private JTextField txtFiltro;
    private DefaultTableModel modelo;
    private JTable tabla;

    public InterfazRegistroCliente() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel pnlFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        pnlFiltros.setBorder(BorderFactory.createTitledBorder("Buscar Cliente"));
        pnlFiltros.add(new JLabel("Documento o Nombre:"));
        txtFiltro = new JTextField(20);
        pnlFiltros.add(txtFiltro);

        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.addActionListener(e -> refrescarTabla());
        pnlFiltros.add(btnBuscar);

        JButton btnLimpiar = new JButton("Ver Todos");
        btnLimpiar.addActionListener(e -> {
            txtFiltro.setText("");
            refrescarTabla();
        });
        pnlFiltros.add(btnLimpiar);

        modelo = new DefaultTableModel(
                new String[]{"ID", "Documento", "Nombre Completo", "Teléfono", "Correo", "Puntos", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabla = new JTable(modelo);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowHeight(24);

        add(pnlFiltros, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 6));
        JButton btnNuevo = new JButton("Registrar Nuevo Cliente");
        JButton btnEditar = new JButton("Editar Seleccionado");
        JButton btnRefrescar = new JButton("Actualizar Lista");

        btnNuevo.addActionListener(e -> abrirDialogoNuevo());
        btnEditar.addActionListener(e -> abrirDialogoEditar());
        btnRefrescar.addActionListener(e -> refrescarTabla());

        pnlBotones.add(btnNuevo);
        pnlBotones.add(btnEditar);
        pnlBotones.add(btnRefrescar);
        add(pnlBotones, BorderLayout.SOUTH);

        refrescarTabla();
    }

    public void refrescarTabla() {
        try {
            List<Cliente> clientes = ctrlCliente.listarClientes(txtFiltro.getText());
            modelo.setRowCount(0);
            for (Cliente c : clientes) {
                modelo.addRow(new Object[]{
                    c.getIdCliente(),
                    c.getDocumento() != null ? c.getDocumento() : "-",
                    c.getNombreCompleto(),
                    c.getTelefono(),
                    c.getCorreo() != null ? c.getCorreo() : "",
                    c.getPuntosAcumulados(),
                    c.getEstado()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al consultar clientes: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void abrirDialogoNuevo() {
        JTextField txtDoc = new JTextField();
        JTextField txtNombre = new JTextField();
        JTextField txtTel = new JTextField();
        JTextField txtCorreo = new JTextField();

        Object[] form = {
            "Documento (*):", txtDoc,
            "Nombre Completo (*):", txtNombre,
            "Teléfono (*):", txtTel,
            "Correo (opcional):", txtCorreo
        };

        int opt = JOptionPane.showConfirmDialog(this, form, "Registrar Nuevo Cliente", JOptionPane.OK_CANCEL_OPTION);
        if (opt == JOptionPane.OK_OPTION) {
            try {
                Cliente c = new Cliente(
                        txtDoc.getText().trim(),
                        txtNombre.getText().trim(),
                        txtTel.getText().trim(),
                        txtCorreo.getText().trim()
                );
                Integer id = ctrlCliente.crearCliente(c);
                JOptionPane.showMessageDialog(this,
                        "Cliente registrado exitosamente (ID: " + id + ", Saldo inicial: 0 pts).",
                        "Registro Exitoso", JOptionPane.INFORMATION_MESSAGE);
                refrescarTabla();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "No se pudo registrar el cliente:\n" + ex.getMessage(),
                        "Validación / Duplicidad", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void abrirDialogoEditar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un cliente de la tabla para editar.");
            return;
        }
        int idCliente = (int) modelo.getValueAt(fila, 0);
        try {
            Cliente actual = ctrlCliente.obtenerClientePorId(idCliente);
            if (actual == null) {
                JOptionPane.showMessageDialog(this, "El cliente seleccionado ya no existe.");
                return;
            }

            JTextField txtDoc = new JTextField(actual.getDocumento() != null ? actual.getDocumento() : "");
            JTextField txtNombre = new JTextField(actual.getNombreCompleto());
            JTextField txtTel = new JTextField(actual.getTelefono());
            JTextField txtCorreo = new JTextField(actual.getCorreo() != null ? actual.getCorreo() : "");
            JComboBox<String> cmbEstado = new JComboBox<>(new String[]{"ACTIVO", "INACTIVO"});
            cmbEstado.setSelectedItem(actual.getEstado());

            Object[] form = {
                "ID Cliente: " + actual.getIdCliente(),
                "Documento (*):", txtDoc,
                "Nombre Completo (*):", txtNombre,
                "Teléfono (*):", txtTel,
                "Correo (opcional):", txtCorreo,
                "Estado:", cmbEstado
            };

            int opt = JOptionPane.showConfirmDialog(this, form, "Editar Perfil de Cliente", JOptionPane.OK_CANCEL_OPTION);
            if (opt == JOptionPane.OK_OPTION) {
                actual.setDocumento(txtDoc.getText().trim());
                actual.setNombreCompleto(txtNombre.getText().trim());
                actual.setTelefono(txtTel.getText().trim());
                actual.setCorreo(txtCorreo.getText().trim());
                actual.setEstado((String) cmbEstado.getSelectedItem());

                ctrlCliente.actualizarCliente(actual);
                JOptionPane.showMessageDialog(this, "Perfil del cliente actualizado correctamente.");
                refrescarTabla();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "No se pudo actualizar el cliente:\n" + ex.getMessage(),
                    "Validación / Error", JOptionPane.WARNING_MESSAGE);
        }
    }
}
