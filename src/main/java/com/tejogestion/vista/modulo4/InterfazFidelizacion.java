package com.tejogestion.vista.modulo4;

import com.tejogestion.config.SesionUsuario;
import javax.swing.*;
import java.awt.*;

/**
 * Panel principal del Módulo 04: Fidelización de Clientes.
 * Integra las 5 historias de usuario en pestañas sincronizadas.
 */
public class InterfazFidelizacion extends JPanel {
    private final InterfazRegistroCliente pnlRegistro;
    private final InterfazHistorialCliente pnlHistorial;
    private final InterfazPuntos pnlPuntos;
    private final InterfazRedencionPuntos pnlRedencion;
    private final InterfazFeedback pnlFeedback;

    public InterfazFidelizacion() {
        this(SesionUsuario.getIdUsuario(), SesionUsuario.getRol());
    }

    public InterfazFidelizacion(int idUsuario, String rolUsuario) {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel lblTitulo = new JLabel("Módulo 04 - Programa de Fidelización de Clientes", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(lblTitulo, BorderLayout.NORTH);

        pnlRegistro = new InterfazRegistroCliente();
        pnlHistorial = new InterfazHistorialCliente();
        pnlPuntos = new InterfazPuntos(idUsuario);
        pnlRedencion = new InterfazRedencionPuntos(idUsuario, rolUsuario);
        pnlFeedback = new InterfazFeedback(idUsuario, rolUsuario);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabs.addTab("Clientes (HU0401)", pnlRegistro);
        tabs.addTab("Historial (HU0402)", pnlHistorial);
        tabs.addTab("Acumular Puntos (HU0403)", pnlPuntos);
        tabs.addTab("Redimir Puntos (HU0404)", pnlRedencion);
        tabs.addTab("Satisfacción (HU0405)", pnlFeedback);

        tabs.addChangeListener(e -> {
            Component sel = tabs.getSelectedComponent();
            if (sel == pnlRegistro) {
                pnlRegistro.refrescarTabla();
            } else if (sel == pnlPuntos) {
                pnlPuntos.recargarDatos();
            } else if (sel == pnlRedencion) {
                pnlRedencion.recargarDatos();
            } else if (sel == pnlFeedback) {
                pnlFeedback.recargarReporte();
            }
        });

        add(tabs, BorderLayout.CENTER);
    }
}
