-- ============================================================
-- SPAEB - Sistema de Procesamiento Automatizado de Extractos Bancarios
-- Script DDL - Creación del esquema de base de datos
-- Versión: 1.0 | Autor: Juan Ignacio Segura
-- Normalización: 3FN | Motor: MySQL 8.0
-- ============================================================

CREATE DATABASE IF NOT EXISTS spaeb_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE spaeb_db;

-- ============================================================
-- Tabla: usuario
-- Almacena los usuarios del sistema con sus roles
-- ============================================================
CREATE TABLE IF NOT EXISTS usuario (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    nombre          VARCHAR(100) NOT NULL,
    email           VARCHAR(150) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    rol             ENUM('ANALISTA', 'ADMINISTRADOR', 'AUDITOR') NOT NULL DEFAULT 'ANALISTA',
    activo          BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_email CHECK (email LIKE '%@%.%')
) ENGINE=InnoDB;

-- ============================================================
-- Tabla: entidad_bancaria
-- Almacena las entidades financieras y su plantilla de parseo
-- ============================================================
CREATE TABLE IF NOT EXISTS entidad_bancaria (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    nombre          VARCHAR(150) NOT NULL,
    codigo_parseo   VARCHAR(50) NOT NULL UNIQUE,
    descripcion     TEXT,
    activo          BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

-- ============================================================
-- Tabla: columna_contable
-- Categorías contables a las que se asignan los movimientos
-- ============================================================
CREATE TABLE IF NOT EXISTS columna_contable (
    id                  INT AUTO_INCREMENT PRIMARY KEY,
    nombre              VARCHAR(100) NOT NULL UNIQUE,
    descripcion         TEXT,
    tipo_imputacion     ENUM('TOTAL', 'DISCRIMINADO') NOT NULL DEFAULT 'TOTAL',
    activo              BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

-- ============================================================
-- Tabla: criterio_clasificacion
-- Reglas (patrones/regex) que asocian descripciones a columnas contables
-- ============================================================
CREATE TABLE IF NOT EXISTS criterio_clasificacion (
    id                      INT AUTO_INCREMENT PRIMARY KEY,
    patron_texto            VARCHAR(255),
    regex                   VARCHAR(500),
    id_columna_contable     INT NOT NULL,
    prioridad               INT NOT NULL DEFAULT 100,
    activo                  BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_criterio_columna
        FOREIGN KEY (id_columna_contable)
        REFERENCES columna_contable(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_patron_o_regex
        CHECK (patron_texto IS NOT NULL OR regex IS NOT NULL)
) ENGINE=InnoDB;

-- ============================================================
-- Tabla: extracto
-- Registra cada extracto bancario procesado
-- ============================================================
CREATE TABLE IF NOT EXISTS extracto (
    id                      INT AUTO_INCREMENT PRIMARY KEY,
    id_entidad              INT NOT NULL,
    numero_cuenta           VARCHAR(50) NOT NULL,
    fecha_inicio            DATE NOT NULL,
    fecha_fin               DATE NOT NULL,
    saldo_inicial           DECIMAL(15,2) NOT NULL,
    saldo_final             DECIMAL(15,2) NOT NULL,
    fecha_procesamiento     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    archivo_pdf_path        VARCHAR(500) NOT NULL,
    usuario_procesamiento   INT NOT NULL,
    estado                  ENUM('PENDIENTE_CLASIFICACION','CLASIFICADO','CONCILIADO','CONCILIADO_CON_DIFERENCIAS') NOT NULL DEFAULT 'PENDIENTE_CLASIFICACION',
    CONSTRAINT fk_extracto_entidad
        FOREIGN KEY (id_entidad)
        REFERENCES entidad_bancaria(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_extracto_usuario
        FOREIGN KEY (usuario_procesamiento)
        REFERENCES usuario(id)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ============================================================
-- Tabla: movimiento
-- Movimientos individuales de cada extracto
-- ============================================================
CREATE TABLE IF NOT EXISTS movimiento (
    id                      INT AUTO_INCREMENT PRIMARY KEY,
    id_extracto             INT NOT NULL,
    fecha                   DATE NOT NULL,
    descripcion             VARCHAR(500) NOT NULL,
    importe                 DECIMAL(15,2) NOT NULL,
    tipo                    ENUM('D','C') NOT NULL COMMENT 'D=Débito, C=Crédito',
    saldo_parcial           DECIMAL(15,2),
    id_columna_contable     INT,
    clasificacion_manual    BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_movimiento_extracto
        FOREIGN KEY (id_extracto)
        REFERENCES extracto(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_movimiento_columna
        FOREIGN KEY (id_columna_contable)
        REFERENCES columna_contable(id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ============================================================
-- Tabla: conciliacion
-- Registro de cada conciliación ejecutada
-- ============================================================
CREATE TABLE IF NOT EXISTS conciliacion (
    id                  INT AUTO_INCREMENT PRIMARY KEY,
    id_extracto         INT NOT NULL UNIQUE,
    saldo_calculado     DECIMAL(15,2) NOT NULL,
    diferencia          DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    fecha_conciliacion  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    usuario             INT NOT NULL,
    estado              ENUM('CONCILIADO','CONCILIADO_CON_DIFERENCIAS') NOT NULL,
    observaciones       TEXT,
    CONSTRAINT fk_conciliacion_extracto
        FOREIGN KEY (id_extracto)
        REFERENCES extracto(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_conciliacion_usuario
        FOREIGN KEY (usuario)
        REFERENCES usuario(id)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ============================================================
-- Índices para optimizar consultas frecuentes
-- ============================================================
CREATE INDEX idx_movimiento_extracto   ON movimiento(id_extracto);
CREATE INDEX idx_movimiento_columna    ON movimiento(id_columna_contable);
CREATE INDEX idx_extracto_entidad      ON extracto(id_entidad);
CREATE INDEX idx_extracto_estado       ON extracto(estado);
CREATE INDEX idx_criterio_activo       ON criterio_clasificacion(activo, prioridad);
