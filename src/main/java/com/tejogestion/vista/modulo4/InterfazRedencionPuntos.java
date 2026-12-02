package com.tejogestion.vista.modulo4;

import com.tejogestion.modulo4.controlador.ControladorCliente;
import com.tejogestion.modulo4.controlador.ControladorPuntos;
import com.tejogestion.modulo4.modelo.Beneficio;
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
 * Vista Swing para redención de puntos por beneficios y administración de catálogo/regla (HU0404).
 */
public class InterfazRedencionPuntos extends JPanel {
    private final ControladorPuntos ctrlPuntos = new ControladorPuntos();
    private final ControladorCliente ctrlCliente = new ControladorCliente();
    private final int idUsuario;
    private final boolean esAdmin;

    private JComboBox<String> cmbCliente;
    private List<Cliente> clientesCache = new ArrayList<>();
    private JLabel lblSaldoVigente;
    private DefaultTableModel modeloBeneficios;
    private JTable tablaBeneficios;
    private List<Beneficio> beneficiosCache = new ArrayList<>();

    public InterfazRedencionPuntos(int idUsuario, String rolUsuario) {
        this.idUsuario = idUsuario;
        this.esAdmin = "Administrador".equalsIgnoreCase(rolUsuario);

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel pnlTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        pnlTop.setBorder(BorderFactory.createTitledBorder("Cliente para Canje"));
        pnlTop.add(new JLabel("Cliente:"));
        cmbCliente = new JComboBox<>();
        cmbCliente.setPreferredSize(new Dimension(300, 26));
        cmbCliente.addActionListener(e -> actualizarSaldo());
        pnlTop.add(cmbCliente);

        lblSaldoVigente = new JLabel("Saldo Vigente: 0 pts");
        lblSaldoVigente.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblSaldoVigente.setForeground(new Color(22, 92, 52));
        pnlTop.add(lblSaldoVigente);

        modeloBeneficios = new DefaultTableModel(
                new String[]{"ID", "Beneficio", "Descripción", "Puntos Requeridos", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaBeneficios = new JTable(modeloBeneficios);
        tablaBeneficios.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaBeneficios.setRowHeight(24);

        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        JButton btnCanjear = new JButton("Canjear Beneficio Seleccionado");
        btnCanjear.addActionListener(e -> canjear());
        pnlBotones.add(btnCanjear);

        JButton btnRefrescar = new JButton("Refrescar");
        btnRefrescar.addActionListener(e -> recargarDatos());
        pnlBotones.add(btnRefrescar);

        if (esAdmin) {
            JButton btnNuevoBen = new JButton("Nuevo Beneficio (Admin)");
            btnNuevoBen.addActionListener(e -> abrirDialogoBeneficio(null));
            pnlBotones.add(btnNuevoBen);

            JButton btnEditarBen = new JButton("Editar Beneficio (Admin)");
            btnEditarBen.addActionListener(e -> editarBeneficioSeleccionado());
            pnlBotones.add(btnEditarBen);

            JButton btnConfigRegla = new JButton("Configurar Tasa de Puntos (Admin)");
            btnConfigRegla.addActionListener(e -> abrirDialogoConfiguracion());
            pnlBotones.add(btnConfigRegla);
        }

        add(pnlTop, BorderLayout.NORTH);
        add(new JScrollPane(tablaBeneficios), BorderLayout.CENTER);
        add(pnlBotones, BorderLayout.SOUTH);

        recargarDatos();
    }

    public void recargarDatos() {
        try {
            int prevIdx = cmbCliente.getSelectedIndex();
            clientesCache = ctrlCliente.listarClientes("");
            cmbCliente.removeAllItems();
            for (Cliente c : clientesCache) {
                cmbCliente.addItem(c.getIdCliente() + " - " + c.getNombreCompleto()
                        + " [" + (c.getDocumento() != null ? c.getDocumento() : "S/D") + "]");
            }
            if (prevIdx >= 0 && prevIdx < clientesCache.size()) {
                cmbCliente.setSelectedIndex(prevIdx);
            }
            actualizarSaldo();

            beneficiosCache = esAdmin ? ctrlPuntos.listarTodosBeneficios() : ctrlPuntos.listarBeneficiosActivos();
            modeloBeneficios.setRowCount(0);
            for (Beneficio b : beneficiosCache) {
                modeloBeneficios.addRow(new Object[]{
                    b.getIdBeneficio(),
                    b.getNombre(),
                    b.getDescripcion() != null ? b.getDescripcion() : "",
                    b.getPuntosRequeridos(),
                    b.isActivo() ? "Activo" : "Inactivo"
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error cargando catálogo de beneficios: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Cliente getClienteSeleccionado() {
        int idx = cmbCliente.getSelectedIndex();
        return (idx >= 0 && idx < clientesCache.size()) ? clientesCache.get(idx) : null;
    }

    private void actualizarSaldo() {
        Cliente sel = getClienteSeleccionado();
        if (sel == null) {
            lblSaldoVigente.setText("Saldo Vigente: 0 pts");
        } else {
            lblSaldoVigente.setText("Saldo Vigente: " + sel.getPuntosAcumulados() + " pts");
        }
    }

    private void canjear() {
        Cliente cli = getClienteSeleccionado();
        int fila = tablaBeneficios.getSelectedRow();
        if (cli == null || fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un cliente y un beneficio del catálogo.");
            return;
        }
        int idBeneficio = (int) modeloBeneficios.getValueAt(fila, 0);
        try {
            MovimientoPuntos comp = ctrlPuntos.redimirBeneficio(cli.getIdCliente(), idBeneficio, idUsuario);
            String ticket = String.format(
                    "========== COMPROBANTE DE CANJE ==========\n" +
                    "Código: %s\n" +
                    "Cliente: %s\n" +
                    "Beneficio: %s\n" +
                    "Puntos Redimidos: -%d pts\n" +
                    "Saldo Restante: %d pts\n" +
                    "==========================================",
                    comp.getCodigoComprobante(), comp.getNombreCliente(),
                    comp.getNombreBeneficio(), comp.getPuntos(), comp.getSaldoResultante());
            JOptionPane.showMessageDialog(this, ticket, "Comprobante de Canje", JOptionPane.INFORMATION_MESSAGE);
            recargarDatos();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "No se pudo realizar el canje:\n" + ex.getMessage(),
                    "Canje Bloqueado", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void editarBeneficioSeleccionado() {
        int fila = tablaBeneficios.getSelectedRow();
        if (fila < 0 || fila >= beneficiosCache.size()) {
            JOptionPane.showMessageDialog(this, "Seleccione un beneficio de la tabla para editar.");
            return;
        }
        abrirDialogoBeneficio(beneficiosCache.get(fila));
    }

    private void abrirDialogoBeneficio(Beneficio existente) {
        JTextField txtNombre = new JTextField(existente != null ? existente.getNombre() : "");
        JTextField txtDesc = new JTextField(existente != null && existente.getDescripcion() != null ? existente.getDescripcion() : "");
        JTextField txtPuntos = new JTextField(existente != null ? String.valueOf(existente.getPuntosRequeridos()) : "20");
        JCheckBox chkActivo = new JCheckBox("Beneficio Activo", existente == null || existente.isActivo());

        Object[] form = {
            "Nombre del Beneficio (*):", txtNombre,
            "Descripción:", txtDesc,
            "Puntos Requeridos (> 0):", txtPuntos,
            chkActivo
        };

        String titulo = existente == null ? "Crear Beneficio" : "Editar Beneficio #" + existente.getIdBeneficio();
        int opt = JOptionPane.showConfirmDialog(this, form, titulo, JOptionPane.OK_CANCEL_OPTION);
        if (opt == JOptionPane.OK_OPTION) {
            try {
                Beneficio b = existente != null ? existente : new Beneficio();
                b.setNombre(txtNombre.getText().trim());
                b.setDescripcion(txtDesc.getText().trim());
                b.setPuntosRequeridos(Integer.parseInt(txtPuntos.getText().trim()));
                b.setActivo(chkActivo.isSelected());

                ctrlPuntos.guardarBeneficio(b);
                JOptionPane.showMessageDialog(this, "Beneficio guardado correctamente.");
                recargarDatos();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error al guardar beneficio:\n" + ex.getMessage(),
                        "Validación / Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void abrirDialogoConfiguracion() {
        try {
            ConfigFidelizacion actual = ctrlPuntos.obtenerConfiguracionActiva();
            JTextField txtRegla = new JTextField(actual.getNombreRegla());
            JTextField txtValorCop = new JTextField(actual.getValorPuntoCop().toPlainString());
            JTextField txtPuntosUnidad = new JTextField(String.valueOf(actual.getPuntosPorUnidad()));

            Object[] form = {
                "Nombre de la Regla:", txtRegla,
                "Valor en COP por unidad ($):", txtValorCop,
                "Puntos otorgados por unidad:", txtPuntosUnidad
            };

            int opt = JOptionPane.showConfirmDialog(this, form, "Configurar Tasa de Puntos", JOptionPane.OK_CANCEL_OPTION);
            if (opt == JOptionPane.OK_OPTION) {
                actual.setNombreRegla(txtRegla.getText().trim());
                actual.setValorPuntoCop(new BigDecimal(txtValorCop.getText().trim()));
                actual.setPuntosPorUnidad(Integer.parseInt(txtPuntosUnidad.getText().trim()));
                actual.setActiva(true);

                ctrlPuntos.actualizarConfiguracion(actual);
                JOptionPane.showMessageDialog(this, "Configuración de fidelización actualizada correctamente.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al actualizar configuración:\n" + ex.getMessage(),
                    "Validación / Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
