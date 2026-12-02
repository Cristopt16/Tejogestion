package com.tejogestion.modulo4.test;

import com.tejogestion.modulo4.controlador.*;
import com.tejogestion.modulo4.modelo.*;
import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

/**
 * Clase ejecutable de pruebas QA para el Módulo 04: Fidelización de Clientes.
 * Ejecuta los 10 casos de prueba (CP-0401 a CP-0410) e imprime
 * el resultado en consola de forma ordenada.
 */
public class TestModulo4QA {

    public static void main(String[] args) {
        ControladorFidelizacion ctrlFid = new ControladorFidelizacion();
        ControladorCliente ctrlCli = ctrlFid.getControladorCliente();
        ControladorPuntos ctrlPts = ctrlFid.getControladorPuntos();
        ControladorFeedback ctrlFb = ctrlFid.getControladorFeedback();

        int idUsuarioPrueba = 1; // Administrador
        long sufijo = System.currentTimeMillis() % 100000;
        String docPrueba = "QA" + sufijo;

        try {
            System.out.println("============================================================");
            System.out.println("  INICIO PRUEBAS QA - MÓDULO 04: FIDELIZACIÓN DE CLIENTES");
            System.out.println("============================================================\n");

            // CP-0401: Creación exitosa de cliente con saldo 0 e historial inicializado
            Cliente cli = new Cliente(docPrueba, "Andrés Felipe Rojas", "3157778899", "andres.rojas@ejemplo.com");
            int idCli = ctrlCli.crearCliente(cli);
            Cliente creado = ctrlCli.obtenerClientePorId(idCli);
            HistorialCliente histInit = ctrlCli.consultarHistorialPorId(idCli, null, null, "Todos");
            if (creado != null && creado.getPuntosAcumulados() == 0
                    && "ACTIVO".equalsIgnoreCase(creado.getEstado()) && histInit != null && histInit.getIdHistorial() != null) {
                System.out.println("[CP-0401] APROBADO: Cliente creado (ID=" + idCli + ", Doc=" + docPrueba
                        + ", Puntos=0, Historial ID=" + histInit.getIdHistorial() + ").");
            } else {
                System.out.println("[CP-0401] FALLIDO: No se inicializó correctamente el cliente o su historial.");
            }

            // CP-0402: Rechazo de documento duplicado y actualización de perfil
            try {
                Cliente cliDup = new Cliente(docPrueba, "Otro Nombre", "3001112233", null);
                ctrlCli.crearCliente(cliDup);
                System.out.println("[CP-0402] FALLIDO: No se bloqueó el documento duplicado.");
            } catch (IllegalArgumentException e) {
                creado.setTelefono("3169990000");
                creado.setNombreCompleto("Andrés Rojas Actualizado");
                ctrlCli.actualizarCliente(creado);
                Cliente editado = ctrlCli.obtenerClientePorId(idCli);
                if ("3169990000".equals(editado.getTelefono())) {
                    System.out.println("[CP-0402] APROBADO: Duplicidad bloqueada (" + e.getMessage() + ") y perfil actualizado.");
                } else {
                    System.out.println("[CP-0402] FALLIDO: No se reflejó la actualización del cliente.");
                }
            }

            // CP-0403: Acreditación atómica de puntos ($25.000 COP -> 25 pts)
            MovimientoPuntos movAcu = ctrlPts.acreditarPuntos(
                    idCli, idUsuarioPrueba, null, null, new BigDecimal("25000.00"), "Consumo prueba QA bar");
            Cliente postAcu = ctrlCli.obtenerClientePorId(idCli);
            if (movAcu != null && movAcu.getPuntos() == 25 && postAcu.getPuntosAcumulados() == 25) {
                System.out.println("[CP-0403] APROBADO: Acreditados +" + movAcu.getPuntos()
                        + " pts (Saldo actual=" + postAcu.getPuntosAcumulados() + " pts).");
            } else {
                System.out.println("[CP-0403] FALLIDO: El cálculo o la acreditación de puntos no coincide.");
            }

            // CP-0404: Omisión/rechazo controlado sin cliente o monto <= 0
            try {
                ctrlPts.acreditarPuntos(null, idUsuarioPrueba, null, null, new BigDecimal("10000.00"), "Sin cliente");
                System.out.println("[CP-0404] FALLIDO: No se controló acreditación sin cliente.");
            } catch (IllegalArgumentException eSinCli) {
                try {
                    ctrlPts.acreditarPuntos(idCli, idUsuarioPrueba, null, null, BigDecimal.ZERO, "Monto cero");
                    System.out.println("[CP-0404] FALLIDO: No se rechazó monto <= 0.");
                } catch (IllegalArgumentException eMonto) {
                    System.out.println("[CP-0404] APROBADO: Acreditación inválida bloqueada -> " + eMonto.getMessage());
                }
            }

            // CP-0405: Consulta de historial consolidado por documento y filtros
            Date hoy = Date.valueOf(LocalDate.now());
            HistorialCliente hist = ctrlCli.consultarHistorial(docPrueba, hoy, hoy, "Todos");
            if (hist != null && hist.getTotalVisitas() == 1
                    && hist.getConsumoAcumulado().compareTo(new BigDecimal("25000.00")) == 0
                    && !hist.getRegistros().isEmpty()) {
                System.out.println("[CP-0405] APROBADO: Historial consolidado (Visitas=" + hist.getTotalVisitas()
                        + ", Consumo=$" + hist.getConsumoAcumulado().toPlainString()
                        + ", Movimientos=" + hist.getRegistros().size() + ").");
            } else {
                System.out.println("[CP-0405] FALLIDO: El historial consolidado no refleja la visita/consumo esperado.");
            }

            // CP-0406: Cliente inexistente controlado y validación de rango de fechas
            HistorialCliente histInex = ctrlCli.consultarHistorial("NO_EXISTE_999999", null, null, "Todos");
            try {
                ctrlCli.consultarHistorial(docPrueba, Date.valueOf(LocalDate.now().plusDays(5)), hoy, "Todos");
                System.out.println("[CP-0406] FALLIDO: No se rechazó fechaInicio > fechaFin.");
            } catch (IllegalArgumentException eFecha) {
                if (histInex == null) {
                    System.out.println("[CP-0406] APROBADO: Cliente inexistente controlado (null) y rango inválido bloqueado -> " + eFecha.getMessage());
                } else {
                    System.out.println("[CP-0406] FALLIDO: Cliente inexistente no devolvió null.");
                }
            }

            // CP-0407: Redención exitosa de beneficio activo (15 pts -> saldo 10 pts)
            MovimientoPuntos canje = ctrlPts.redimirBeneficio(idCli, 1, idUsuarioPrueba);
            Cliente postCanje = ctrlCli.obtenerClientePorId(idCli);
            if (canje != null && canje.getSaldoResultante() == 10 && postCanje.getPuntosAcumulados() == 10) {
                System.out.println("[CP-0407] APROBADO: Canje '" + canje.getNombreBeneficio()
                        + "' (" + canje.getCodigoComprobante() + "), saldo restante = " + postCanje.getPuntosAcumulados() + " pts.");
            } else {
                System.out.println("[CP-0407] FALLIDO: La redención no descontó los puntos correctamente.");
            }

            // CP-0408: Bloqueo de redención por puntos insuficientes (tiene 10, beneficio #2 pide 25)
            try {
                ctrlPts.redimirBeneficio(idCli, 2, idUsuarioPrueba);
                System.out.println("[CP-0408] FALLIDO: No se bloqueó redención con saldo insuficiente.");
            } catch (IllegalStateException eSaldo) {
                System.out.println("[CP-0408] APROBADO: Canje bloqueado por saldo insuficiente -> " + eSaldo.getMessage());
            }

            // CP-0409: Gestión administrativa de beneficio y configuración de tasa
            Beneficio nuevoBen = new Beneficio(null, "Combo Tejo QA " + sufijo, "Beneficio temporal QA", 50, true);
            int idBen = ctrlPts.guardarBeneficio(nuevoBen);
            ConfigFidelizacion cfgOrig = ctrlPts.obtenerConfiguracionActiva();
            ConfigFidelizacion cfgTemp = new ConfigFidelizacion(
                    cfgOrig.getIdConfig(), "Regla QA Doble", new BigDecimal("500.00"), 1, true);
            ctrlPts.actualizarConfiguracion(cfgTemp);
            ConfigFidelizacion cfgLeida = ctrlPts.obtenerConfiguracionActiva();
            int ptsCalculados = cfgLeida.calcularPuntos(new BigDecimal("2000.00"));
            // Restaurar configuración original
            ctrlPts.actualizarConfiguracion(cfgOrig);
            if (idBen > 0 && ptsCalculados == 4) {
                System.out.println("[CP-0409] APROBADO: Beneficio creado (ID=" + idBen + ") y regla configurada/restaurada correctamente.");
            } else {
                System.out.println("[CP-0409] FALLIDO: Error en gestión de beneficio o regla de puntos.");
            }

            // CP-0410: Encuesta de satisfacción (rango 1..5, máx 300 chars y promedio)
            try {
                ctrlFb.registrarEncuesta(new EncuestaSatisfaccion(docPrueba, 6, "Fuera de rango"));
                System.out.println("[CP-0410] FALLIDO: No se bloqueó calificación > 5.");
            } catch (IllegalArgumentException eCalif) {
                int idEnc = ctrlFb.registrarEncuesta(new EncuestaSatisfaccion(docPrueba, 5, "Excelente atención en canchas y bar."));
                List<EncuestaSatisfaccion> encuestas = ctrlFb.listarEncuestas();
                double prom = ctrlFb.obtenerPromedioSatisfaccion();
                if (idEnc > 0 && !encuestas.isEmpty() && prom >= 1.0 && prom <= 5.0) {
                    System.out.println(String.format("[CP-0410] APROBADO: Validación de rango (%s) y encuesta registrada (ID=%d, Promedio=%.2f/5.00).",
                            eCalif.getMessage(), idEnc, prom));
                } else {
                    System.out.println("[CP-0410] FALLIDO: Error consultando encuestas o promedio.");
                }
            }

            System.out.println("\n============================================================");
            System.out.println("  FIN DE PRUEBAS QA - MÓDULO 04");
            System.out.println("============================================================");
        } catch (Exception ex) {
            System.err.println("ERROR INESPERADO durante las pruebas del Módulo 04:");
            ex.printStackTrace();
        }
    }
}
