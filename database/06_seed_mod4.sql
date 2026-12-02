-- ==========================================================
-- DATOS SEMILLA MÓDULO 04: FIDELIZACIÓN DE CLIENTES (TejoGestion)
-- Este script es idempotente (solo usa INSERT IGNORE / UPDATE seguro).
-- ==========================================================
USE tejogestion;

-- Configuración de tasa de puntos por defecto: 1 punto por cada $1.000 COP
INSERT IGNORE INTO CONFIG_FIDELIZACION (id_config, nombre_regla, valor_punto_cop, puntos_por_unidad, activa) VALUES
(1, 'Estándar: 1 punto por cada $1.000 COP', 1000.00, 1, TRUE);

-- Catálogo inicial de beneficios
INSERT IGNORE INTO BENEFICIO (id_beneficio, nombre, descripcion, puntos_requeridos, activo) VALUES
(1, 'Gaseosa Gratis 400ml', 'Bebida personal de cortesía en zona de bar', 15, TRUE),
(2, 'Mecha de Tejo Adicional', 'Paquete de mechas reglamentarias para partida', 25, TRUE),
(3, 'Descuento 20% Consumo Bar', 'Aplicable a una factura de bar del mismo día', 40, TRUE),
(4, '1 Hora de Cancha Gratis', 'Hora de alquiler en cancha estándar (sujeta a disponibilidad)', 60, TRUE);

-- Clientes de prueba para demostración inmediata del Módulo 04
INSERT IGNORE INTO CLIENTE (id_cliente, documento, nombre, apellido, nombre_completo, telefono, correo, puntos_acumulados, estado) VALUES
(1, '1000100100', 'Carlos', 'Mendoza', 'Carlos Mendoza', '3001234567', 'carlos.mendoza@ejemplo.com', 30, 'ACTIVO'),
(2, '1000200200', 'Laura', 'Gómez', 'Laura Gómez', '3109876543', 'laura.gomez@ejemplo.com', 10, 'ACTIVO');

INSERT IGNORE INTO HISTORIAL_CLIENTE (ref_cliente, total_visitas, consumo_acumulado, ultima_visita) VALUES
(1, 2, 30000.00, NOW()),
(2, 1, 10000.00, NOW());
