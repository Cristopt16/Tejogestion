package com.tejogestion.vista.modulo4;

import com.tejogestion.modulo4.controlador.ControladorFeedback;
import com.tejogestion.modulo4.modelo.EncuestaSatisfaccion;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Vista Swing para registro de encuestas de satisfacción y reporte administrativo (HU0405).
 */
public class InterfazFeedback extends JPanel {
    private final ControladorFeedback ctrlFeedback = new ControladorFeedback();
    private final int idUsuario;
    private final boolean esAdmin;

    private JComboBox<Integer> cmbCalificacion;
    private JTextField txtDocumento;
    private JTextArea txtComentario;
    private JLabel lblContador;
    private JLabel lblPromedio;
    private DefaultTableModel modeloEncuestas;

    public InterfazFeedback(int idUsuario, String rolUsuario) {
        this.idUsuario = idUsuario;
        this.esAdmin = "Administrador".equalsIgnoreCase(rolUsuario);

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBorder(BorderFactory.createTitledBorder("Registrar Nivel de Satisfacción"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        pnlForm.add(new JLabel("Calificación (1 a 5) (*):"), gbc);
        cmbCalificacion = new JComboBox<>(new Integer[]{5, 4, 3, 2, 1});
        gbc.gridx = 1;
        pnlForm.add(cmbCalificacion, gbc);

        gbc.gridx = 2;
        pnlForm.add(new JLabel("Documento Cliente (opcional):"), gbc);
        txtDocumento = new JTextField(14);
        gbc.gridx = 3;
        pnlForm.add(txtDocumento, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        pnlForm.add(new JLabel("Comentario (máx. 300 chars):"), gbc);
        txtComentario = new JTextArea(3, 35);
        txtComentario.setLineWrap(true);
        txtComentario.setWrapStyleWord(true);
        lblContador = new JLabel("0 / 300 caracteres");
        txtComentario.getDocument().addDocumentListener(new DocumentListener() {
            private void upd() {
                int len = txtComentario.getText().length();
                lblContador.setText(len + " / 300 caracteres");
                lblContador.setForeground(len > 300 ? Color.RED : new Color(80, 80, 80));
            }
            @Override public void insertUpdate(DocumentEvent e) { upd(); }
            @Override public void removeUpdate(DocumentEvent e) { upd(); }
            @Override public void changedUpdate(DocumentEvent e) { upd(); }
        });
        gbc.gridx = 1; gbc.gridwidth = 2;
        pnlForm.add(new JScrollPane(txtComentario), gbc);

        JButton btnEnviar = new JButton("Enviar Encuesta");
        btnEnviar.addActionListener(e -> enviarEncuesta());
        gbc.gridx = 3; gbc.gridwidth = 1;
        pnlForm.add(btnEnviar, gbc);

        gbc.gridx = 1; gbc.gridy = 2;
        pnlForm.add(lblContador, gbc);

        add(pnlForm, BorderLayout.NORTH);

        if (esAdmin) {
            JPanel pnlReporte = new JPanel(new BorderLayout(6, 6));
            pnlReporte.setBorder(BorderFactory.createTitledBorder("Resultados y Promedio de Satisfacción (Administrador)"));

            JPanel pnlProm = new JPanel(new BorderLayout());
            lblPromedio = new JLabel("Promedio General: 0.00 / 5.00");
            lblPromedio.setFont(new Font("Segoe UI", Font.BOLD, 15));
            lblPromedio.setForeground(new Color(22, 92, 52));
            JButton btnActualizar = new JButton("Actualizar Reporte");
            btnActualizar.addActionListener(e -> recargarReporte());
            pnlProm.add(lblPromedio, BorderLayout.WEST);
            pnlProm.add(btnActualizar, BorderLayout.EAST);

            modeloEncuestas = new DefaultTableModel(
                    new String[]{"ID", "Fecha / Hora", "Cliente", "Documento", "Calificación", "Comentario"}, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            JTable tabla = new JTable(modeloEncuestas);
            tabla.setRowHeight(24);

            pnlReporte.add(pnlProm, BorderLayout.NORTH);
            pnlReporte.add(new JScrollPane(tabla), BorderLayout.CENTER);
            add(pnlReporte, BorderLayout.CENTER);

            recargarReporte();
        } else {
            JLabel lblInfo = new JLabel("Gracias por ayudarnos a mejorar el servicio en TejoGestion.", SwingConstants.CENTER);
            lblInfo.setFont(new Font("Segoe UI", Font.ITALIC, 14));
            lblInfo.setForeground(new Color(90, 90, 90));
            add(lblInfo, BorderLayout.CENTER);
        }
    }

    public void recargarReporte() {
        if (!esAdmin) return;
        try {
            double promedio = ctrlFeedback.obtenerPromedioSatisfaccion();
            List<EncuestaSatisfaccion> lista = ctrlFeedback.listarEncuestas();
            lblPromedio.setText(String.format("Promedio General: %.2f / 5.00 (%d encuestas)", promedio, lista.size()));

            modeloEncuestas.setRowCount(0);
            for (EncuestaSatisfaccion e : lista) {
                modeloEncuestas.addRow(new Object[]{
                    e.getIdEncuesta(),
                    e.getFechaHora(),
                    e.getNombreCliente(),
                    e.getDocumentoCliente() != null ? e.getDocumentoCliente() : "-",
                    e.getCalificacion() + " / 5",
                    e.getComentario() != null ? e.getComentario() : ""
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error cargando encuestas: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void enviarEncuesta() {
        try {
            Integer calif = (Integer) cmbCalificacion.getSelectedItem();
            EncuestaSatisfaccion enc = new EncuestaSatisfaccion(
                    txtDocumento.getText().trim(),
                    calif != null ? calif : 0,
                    txtComentario.getText()
            );
            enc.setRefUsuario(idUsuario);

            Integer id = ctrlFeedback.registrarEncuesta(enc);
            JOptionPane.showMessageDialog(this,
                    "¡Encuesta registrada exitosamente! (ID: " + id + ")",
                    "Feedback Guardado", JOptionPane.INFORMATION_MESSAGE);
            txtDocumento.setText("");
            txtComentario.setText("");
            cmbCalificacion.setSelectedIndex(0);
            recargarReporte();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "No se pudo registrar la encuesta:\n" + ex.getMessage(),
                    "Validación", JOptionPane.WARNING_MESSAGE);
        }
    }
}
