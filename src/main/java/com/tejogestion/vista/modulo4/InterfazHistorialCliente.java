package com.tejogestion.vista.modulo4;

import com.tejogestion.modulo4.controlador.ControladorCliente;
import com.tejogestion.modulo4.modelo.HistorialCliente;
import com.tejogestion.modulo4.modelo.HistorialCliente.RegistroActividad;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;

/**
 * Vista Swing para consulta de historial de visitas, compras y puntos de un cliente (HU0402).
 */
public class InterfazHistorialCliente extends JPanel {
    private final ControladorCliente ctrlCliente = new ControladorCliente();

    private JTextField txtCriterio;
    private JTextField txtFechaInicio;
    private JTextField txtFechaFin;
    private JComboBox<String> cmbServicio;
    private JLabel lblClienteInfo;
    private JLabel lblTotalVisitas;
    private JLabel lblConsumoAcumulado;
    private JLabel lblSaldoPuntos;
    private DefaultTableModel modelo;

    public InterfazHistorialCliente() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel pnlFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        pnlFiltros.setBorder(BorderFactory.createTitledBorder("Filtros de Búsqueda de Historial"));

        pnlFiltros.add(new JLabel("Documento / Nombre (*):"));
        txtCriterio = new JTextField(14);
        pnlFiltros.add(txtCriterio);

        pnlFiltros.add(new JLabel("Desde (YYYY-MM-DD):"));
        txtFechaInicio = new JTextField(9);
        pnlFiltros.add(txtFechaInicio);

        pnlFiltros.add(new JLabel("Hasta (YYYY-MM-DD):"));
        txtFechaFin = new JTextField(9);
        pnlFiltros.add(txtFechaFin);

        pnlFiltros.add(new JLabel("Servicio:"));
        cmbServicio = new JComboBox<>(new String[]{"Todos", "Reservas", "Bar"});
        pnlFiltros.add(cmbServicio);

        JButton btnConsultar = new JButton("Consultar");
        btnConsultar.addActionListener(e -> consultar());
        pnlFiltros.add(btnConsultar);

        JPanel pnlResumen = new JPanel(new BorderLayout(6, 6));
        lblClienteInfo = new JLabel("Cliente: (ingrese un documento o nombre y presione Consultar)");
        lblClienteInfo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        pnlResumen.add(lblClienteInfo, BorderLayout.NORTH);

        JPanel pnlTarjetas = new JPanel(new GridLayout(1, 3, 10, 0));
        lblTotalVisitas = crearTarjeta("Total Visitas", "0");
        lblConsumoAcumulado = crearTarjeta("Consumo Acumulado", "$0.00");
        lblSaldoPuntos = crearTarjeta("Saldo de Puntos Actual", "0 pts");
        pnlTarjetas.add(lblTotalVisitas);
        pnlTarjetas.add(lblConsumoAcumulado);
        pnlTarjetas.add(lblSaldoPuntos);
        pnlResumen.add(pnlTarjetas, BorderLayout.CENTER);

        JPanel pnlTop = new JPanel(new BorderLayout(6, 6));
        pnlTop.add(pnlFiltros, BorderLayout.NORTH);
        pnlTop.add(pnlResumen, BorderLayout.CENTER);

        modelo = new DefaultTableModel(
                new String[]{"Fecha / Hora", "Servicio", "Descripción", "Monto ($)", "Puntos", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabla = new JTable(modelo);
        tabla.setRowHeight(24);

        add(pnlTop, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
    }

    private JLabel crearTarjeta(String titulo, String valorInicial) {
        JLabel lbl = new JLabel("<html><center>" + titulo + "<br><b><font size='5'>" + valorInicial + "</font></b></center></html>",
                SwingConstants.CENTER);
        lbl.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(22, 92, 52), 1),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));
        lbl.setOpaque(true);
        lbl.setBackground(new Color(242, 248, 244));
        return lbl;
    }

    private void actualizarTarjeta(JLabel lbl, String titulo, String valor) {
        lbl.setText("<html><center>" + titulo + "<br><b><font size='5' color='#165C34'>" + valor + "</font></b></center></html>");
    }

    private void consultar() {
        try {
            Date fInicio = txtFechaInicio.getText().trim().isEmpty() ? null : Date.valueOf(txtFechaInicio.getText().trim());
            Date fFin = txtFechaFin.getText().trim().isEmpty() ? null : Date.valueOf(txtFechaFin.getText().trim());
            String servicio = (String) cmbServicio.getSelectedItem();

            HistorialCliente hist = ctrlCliente.consultarHistorial(txtCriterio.getText(), fInicio, fFin, servicio);
            if (hist == null) {
                limpiarVista();
                JOptionPane.showMessageDialog(this,
                        "No se encontró ningún cliente que coincida con '" + txtCriterio.getText().trim() + "'.",
                        "Sin Resultados", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            lblClienteInfo.setText("Cliente: " + hist.getCliente().getNombreCompleto()
                    + " | Doc: " + (hist.getCliente().getDocumento() != null ? hist.getCliente().getDocumento() : "N/A")
                    + " | Estado: " + hist.getCliente().getEstado());
            actualizarTarjeta(lblTotalVisitas, "Total Visitas", String.valueOf(hist.getTotalVisitas()));
            actualizarTarjeta(lblConsumoAcumulado, "Consumo Acumulado", "$" + hist.getConsumoAcumulado().toPlainString());
            actualizarTarjeta(lblSaldoPuntos, "Saldo de Puntos Actual", hist.getCliente().getPuntosAcumulados() + " pts");

            modelo.setRowCount(0);
            for (RegistroActividad reg : hist.getRegistros()) {
                modelo.addRow(new Object[]{
                    reg.getFechaHora(),
                    reg.getTipoServicio(),
                    reg.getDescripcion(),
                    "$" + reg.getMonto().toPlainString(),
                    reg.getPuntos() > 0 ? "+" + reg.getPuntos() : String.valueOf(reg.getPuntos()),
                    reg.getEstado()
                });
            }

            if (hist.getRegistros().isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "El cliente no registra movimientos para los filtros seleccionados.",
                        "Historial Vacío", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Verifique los datos de consulta:\n" + ex.getMessage(),
                    "Validación", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al consultar historial: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpiarVista() {
        lblClienteInfo.setText("Cliente: (sin coincidencias)");
        actualizarTarjeta(lblTotalVisitas, "Total Visitas", "0");
        actualizarTarjeta(lblConsumoAcumulado, "Consumo Acumulado", "$0.00");
        actualizarTarjeta(lblSaldoPuntos, "Saldo de Puntos Actual", "0 pts");
        modelo.setRowCount(0);
    }
}
