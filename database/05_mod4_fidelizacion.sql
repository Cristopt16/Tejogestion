-- ==========================================================
-- SPRINT 4 - MÓDULO 04: FIDELIZACIÓN DE CLIENTES (TejoGestion)
-- Script idempotente y NO destructivo (MariaDB 10.4+).
-- Prerrequisitos: tejogestion.sql, 02_mod2_inventario_ventas.sql,
--                 03_mod3_torneos.sql
-- ==========================================================
USE tejogestion;

-- 1. Ampliación no destructiva de la tabla CLIENTE existente
ALTER TABLE CLIENTE
    ADD COLUMN IF NOT EXISTS documento VARCHAR(30) NULL AFTER id_cliente,
    ADD COLUMN IF NOT EXISTS nombre_completo VARCHAR(150) NULL AFTER apellido,
    ADD COLUMN IF NOT EXISTS puntos_acumulados INT(11) NOT NULL DEFAULT 0 AFTER correo,
    ADD COLUMN IF NOT EXISTS estado VARCHAR(20) NOT NULL DEFAULT 'ACTIVO' AFTER puntos_acumulados,
    ADD COLUMN IF NOT EXISTS fecha_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP AFTER estado;

CREATE UNIQUE INDEX IF NOT EXISTS uk_cliente_documento ON CLIENTE (documento);

-- 2. HISTORIAL_CLIENTE
CREATE TABLE IF NOT EXISTS HISTORIAL_CLIENTE (
    id_historial INT(11) NOT NULL AUTO_INCREMENT,
    ref_cliente INT(11) NOT NULL,
    total_visitas INT(11) NOT NULL DEFAULT 0,
    consumo_acumulado DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    ultima_visita DATETIME NULL,
    fecha_actualizacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT pk_historial_cliente PRIMARY KEY (id_historial),
    CONSTRAINT uk_historial_cliente UNIQUE (ref_cliente),
    CONSTRAINT fk_historial_cliente FOREIGN KEY (ref_cliente)
        REFERENCES CLIENTE(id_cliente) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT chk_historial_visitas CHECK (total_visitas >= 0),
    CONSTRAINT chk_historial_consumo CHECK (consumo_acumulado >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. BENEFICIO
CREATE TABLE IF NOT EXISTS BENEFICIO (
    id_beneficio INT(11) NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    descripcion VARCHAR(255) NULL,
    puntos_requeridos INT(11) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_beneficio PRIMARY KEY (id_beneficio),
    CONSTRAINT uk_beneficio_nombre UNIQUE (nombre),
    CONSTRAINT chk_beneficio_puntos CHECK (puntos_requeridos > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. CONFIG_FIDELIZACION
CREATE TABLE IF NOT EXISTS CONFIG_FIDELIZACION (
    id_config INT(11) NOT NULL AUTO_INCREMENT,
    nombre_regla VARCHAR(80) NOT NULL DEFAULT 'Regla General',
    valor_punto_cop DECIMAL(10,2) NOT NULL DEFAULT 1000.00,
    puntos_por_unidad INT(11) NOT NULL DEFAULT 1,
    activa BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_actualizacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT pk_config_fidelizacion PRIMARY KEY (id_config),
    CONSTRAINT chk_config_valor CHECK (valor_punto_cop > 0),
    CONSTRAINT chk_config_puntos CHECK (puntos_por_unidad >= 1)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 5. MOVIMIENTO_PUNTOS
CREATE TABLE IF NOT EXISTS MOVIMIENTO_PUNTOS (
    id_movimiento INT(11) NOT NULL AUTO_INCREMENT,
    ref_cliente INT(11) NOT NULL,
    ref_usuario INT(11) NULL,
    ref_venta INT(11) NULL,
    ref_reserva INT(11) NULL,
    ref_beneficio INT(11) NULL,
    tipo_movimiento VARCHAR(20) NOT NULL,
    puntos INT(11) NOT NULL,
    monto_asociado DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    descripcion VARCHAR(255) NULL,
    codigo_comprobante VARCHAR(40) NULL,
    fecha_hora DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_movimiento_puntos PRIMARY KEY (id_movimiento),
    CONSTRAINT fk_mp_cliente FOREIGN KEY (ref_cliente)
        REFERENCES CLIENTE(id_cliente) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_mp_usuario FOREIGN KEY (ref_usuario)
        REFERENCES USUARIO(id_usuario) ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT fk_mp_venta FOREIGN KEY (ref_venta)
        REFERENCES VENTA(id_venta) ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT fk_mp_reserva FOREIGN KEY (ref_reserva)
        REFERENCES RESERVA(id_reserva) ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT fk_mp_beneficio FOREIGN KEY (ref_beneficio)
        REFERENCES BENEFICIO(id_beneficio) ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT chk_mp_puntos CHECK (puntos > 0),
    CONSTRAINT chk_mp_tipo CHECK (tipo_movimiento IN ('ACUMULACION', 'REDENCION'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 6. ENCUESTA_SATISFACCION
CREATE TABLE IF NOT EXISTS ENCUESTA_SATISFACCION (
    id_encuesta INT(11) NOT NULL AUTO_INCREMENT,
    ref_cliente INT(11) NULL,
    ref_usuario INT(11) NULL,
    documento_cliente VARCHAR(30) NULL,
    calificacion INT(11) NOT NULL,
    comentario VARCHAR(300) NULL,
    fecha_hora DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_encuesta PRIMARY KEY (id_encuesta),
    CONSTRAINT fk_enc_cliente FOREIGN KEY (ref_cliente)
        REFERENCES CLIENTE(id_cliente) ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT fk_enc_usuario FOREIGN KEY (ref_usuario)
        REFERENCES USUARIO(id_usuario) ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT chk_enc_calificacion CHECK (calificacion BETWEEN 1 AND 5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
