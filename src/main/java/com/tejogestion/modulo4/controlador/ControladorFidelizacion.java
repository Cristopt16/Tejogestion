package com.tejogestion.modulo4.controlador;

/**
 * Coordinador general del Módulo 04: Fidelización de Clientes.
 */
public class ControladorFidelizacion {
    private final ControladorCliente controladorCliente = new ControladorCliente();
    private final ControladorPuntos controladorPuntos = new ControladorPuntos();
    private final ControladorFeedback controladorFeedback = new ControladorFeedback();

    public ControladorCliente getControladorCliente() { return controladorCliente; }
    public ControladorPuntos getControladorPuntos() { return controladorPuntos; }
    public ControladorFeedback getControladorFeedback() { return controladorFeedback; }
}
