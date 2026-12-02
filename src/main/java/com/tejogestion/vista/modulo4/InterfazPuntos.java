package com.tejogestion.vista.modulo4;

import com.tejogestion.modulo4.controlador.ControladorCliente;
import com.tejogestion.modulo4.controlador.ControladorPuntos;
import com.tejogestion.modulo4.modelo.Cliente;
import com.tejogestion.modulo4.modelo.ConfigFidelizacion;
import com.tejogestion.modulo4.modelo.MovimientoPuntos;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Vista Swing para acreditar puntos por consumos de bar o reservas (HU0403).
 */
public class InterfazPuntos extends JPanel {
    private final ControladorPuntos ctrlPuntos = new ControladorPuntos();
    private final ControladorCliente ctrlCliente = new ControladorCliente();
    private final int idUsuario;

    private JLabel lblReglaActiva;
    private JComboBox<String> cmbCliente;
    private List<Cliente> clientesCache = new ArrayList<>();
    private JComboBox<String> cmbOrigen;
    private JComboBox<String> cmbOperacion;
    private List<String[]> operacionesCache = new ArrayList<>();
    private JTextField txtMonto;
    private JTextField txtDescripcion;
    private DefaultTableModel modeloMovs;

    public InterfazPuntos(int idUsuario) {
        this.idUsuario = idUsuario;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBorder(BorderFactory.createTitledBorder("Acreditar Puntos por Consumo o Reserva"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        lblReglaActiva = new JLabel("Regla activa: cargando...");
        lblReglaActiva.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblReglaActiva.setForeground(new Color(22, 92, 52));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 4;
        pnlForm.add(lblReglaActiva, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1;
        pnlForm.add(new JLabel("Cliente (*):"), gbc);
        cmbCliente = new JComboBox<>();
        cmbCliente.setPreferredSize(new Dimension(280, 26));
        cmbCliente.addActionListener(e -> cargarMovimientosCliente());
        gbc.gridx = 1;
        pnlForm.add(cmbCliente, gbc);

        gbc.gridx = 2;
        pnlForm.add(new JLabel("Origen:"), gbc);
        cmbOrigen = new JComboBox<>(new String[]{"Operación Manual", "Venta de Bar", "Reserva de Cancha"});
        cmbOrigen.addActionListener(e -> cargarOperacionesOrigen());
        gbc.gridx = 3;
        pnlForm.add(cmbOrigen, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        pnlForm.add(new JLabel("Operación asociada:"), gbc);
        cmbOperacion = new JComboBox<>();
        cmbOperacion.setPreferredSize(new Dimension(280, 26));
        cmbOperacion.addActionListener(e -> autocompletarMontoDesdeVenta());
        gbc.gridx = 1;
        pnlForm.add(cmbOperacion, gbc);

        gbc.gridx = 2;
        pnlForm.add(new JLabel("Monto ($ COP):"), gbc);
        txtMonto = new JTextField(12);
        gbc.gridx = 3;
        pnlForm.add(txtMonto, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        pnlForm.add(new JLabel("Descripción:"), gbc);
        txtDescripcion = new JTextField(24);
        gbc.gridx = 1; gbc.gridwidth = 2;
        pnlForm.add(txtDescripcion, gbc);

        JButton btnAcreditar = new JButton("Acreditar Puntos");
        btnAcreditar.addActionListener(e -> acreditar());
        gbc.gridx = 3; gbc.gridwidth = 1;
        pnlForm.add(btnAcreditar, gbc);

        modeloMovs = new DefaultTableModel(
                new String[]{"ID", "Fecha / Hora", "Tipo", "Puntos", "Monto ($)", "Comprobante", "Descripción"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabla = new JTable(modeloMovs);
        tabla.setRowHeight(24);

        JPanel pnlCentro = new JPanel(new BorderLayout(5, 5));
        pnlCentro.add(new JLabel("Historial Reciente de Puntos del Cliente Seleccionado:"), BorderLayout.NORTH);
        pnlCentro.add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel pnlBot = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton btnRefrescar = new JButton("Actualizar Datos");
        btnRefrescar.addActionListener(e -> recargarDatos());
        pnlBot.add(btnRefrescar);

        add(pnlForm, BorderLayout.NORTH);
        add(pnlCentro, BorderLayout.CENTER);
        add(pnlBot, BorderLayout.SOUTH);

        recargarDatos();
    }

    public void recargarDatos() {
        try {
            ConfigFidelizacion cfg = ctrlPuntos.obtenerConfiguracionActiva();
            lblReglaActiva.setText(String.format("Regla vigente: %d punto(s) por cada $%s COP (%s)",
                    cfg.getPuntosPorUnidad(), cfg.getValorPuntoCop().toPlainString(), cfg.getNombreRegla()));

            clientesCache = ctrlCliente.listarClientes("");
            cmbCliente.removeAllItems();
            cmbCliente.addItem("-- Sin cliente registrado (Omitir) --");
            for (Cliente c : clientesCache) {
                cmbCliente.addItem(c.getIdCliente() + " - " + c.getNombreCompleto()
                        + " [" + (c.getDocumento() != null ? c.getDocumento() : "S/D") + " | "
                        + c.getPuntosAcumulados() + " pts]");
            }
            cargarOperacionesOrigen();
            cargarMovimientosCliente();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error cargando datos de puntos: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarOperacionesOrigen() {
        String origen = (String) cmbOrigen.getSelectedItem();
        cmbOperacion.removeAllItems();
        operacionesCache.clear();
        try {
            if ("Venta de Bar".equals(origen)) {
                operacionesCache = ctrlPuntos.listarVentasRecientes();
                for (String[] v : operacionesCache) {
                    cmbOperacion.addItem("Venta #" + v[0] + " - $" + v[1] + " (" + v[2] + ")");
                }
                cmbOperacion.setEnabled(true);
            } else if ("Reserva de Cancha".equals(origen)) {
                operacionesCache = ctrlPuntos.listarReservasRecientes();
                for (String[] r : operacionesCache) {
                    cmbOperacion.addItem("Reserva #" + r[0] + " - " + r[1] + " (" + r[2] + ")");
                }
                cmbOperacion.setEnabled(true);
            } else {
                cmbOperacion.addItem("N/A - Registro directo");
                cmbOperacion.setEnabled(false);
            }
        } catch (Exception ex) {
            cmbOperacion.addItem("Error al cargar");
        }
    }

    private void autocompletarMontoDesdeVenta() {
        if ("Venta de Bar".equals(cmbOrigen.getSelectedItem())) {
            int idx = cmbOperacion.getSelectedIndex();
            if (idx >= 0 && idx < operacionesCache.size()) {
                txtMonto.setText(operacionesCache.get(idx)[1]);
            }
        }
    }

    private Cliente getClienteSeleccionado() {
        int idx = cmbCliente.getSelectedIndex() - 1;
        return (idx >= 0 && idx < clientesCache.size()) ? clientesCache.get(idx) : null;
    }

    private void cargarMovimientosCliente() {
        Cliente sel = getClienteSeleccionado();
        if (sel == null) {
            modeloMovs.setRowCount(0);
            return;
        }
        try {
            List<MovimientoPuntos> movs = ctrlPuntos.listarMovimientosCliente(sel.getIdCliente());
            modeloMovs.setRowCount(0);
            for (MovimientoPuntos m : movs) {
                modeloMovs.addRow(new Object[]{
                    m.getIdMovimiento(), m.getFechaHora(), m.getTipoMovimiento(),
                    m.getPuntos(), "$" + m.getMontoAsociado().toPlainString(),
                    m.getCodigoComprobante(), m.getDescripcion()
                });
            }
        } catch (Exception ex) {
            modeloMovs.setRowCount(0);
        }
    }

    private void acreditar() {
        Cliente sel = getClienteSeleccionado();
        if (sel == null) {
            JOptionPane.showMessageDialog(this,
                    "Operación sin cliente registrado: se omite la acumulación de puntos.",
                    "Acumulación Omitida", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            BigDecimal monto = new BigDecimal(txtMonto.getText().trim());
            if (monto.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this,
                        "El monto debe ser mayor a $0 para acreditar puntos.",
                        "Acumulación Omitida", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Integer idVenta = null;
            Integer idReserva = null;
            int idxOp = cmbOperacion.getSelectedIndex();
            if ("Venta de Bar".equals(cmbOrigen.getSelectedItem()) && idxOp >= 0 && idxOp < operacionesCache.size()) {
                idVenta = Integer.parseInt(operacionesCache.get(idxOp)[0]);
            } else if ("Reserva de Cancha".equals(cmbOrigen.getSelectedItem()) && idxOp >= 0 && idxOp < operacionesCache.size()) {
                idReserva = Integer.parseInt(operacionesCache.get(idxOp)[0]);
            }

            MovimientoPuntos mov = ctrlPuntos.acreditarPuntos(
                    sel.getIdCliente(), idUsuario, idVenta, idReserva, monto, txtDescripcion.getText().trim());
            if (mov == null) {
                JOptionPane.showMessageDialog(this,
                        "El monto ingresado es inferior al mínimo requerido para otorgar 1 punto.",
                        "Acumulación Omitida", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            JOptionPane.showMessageDialog(this,
                    String.format("Acreditación exitosa.\nCliente: %s\nPuntos sumados: +%d\nNuevo saldo: %d pts\nComprobante: %s",
                            mov.getNombreCliente(), mov.getPuntos(), mov.getSaldoResultante(), mov.getCodigoComprobante()),
                    "Puntos Acreditados", JOptionPane.INFORMATION_MESSAGE);
            txtMonto.setText("");
            txtDescripcion.setText("");
            recargarDatos();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ingrese un monto numérico válido.",
                    "Validación", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "No se pudieron acreditar los puntos:\n" + ex.getMessage(),
                    "Error / Validación", JOptionPane.WARNING_MESSAGE);
        }
    }
}
