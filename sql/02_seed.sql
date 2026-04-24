-- ============================================================
-- SPAEB - Datos iniciales (seed)
-- Script DML - Carga de datos de prueba y configuración base
-- ============================================================

USE spaeb_db;

-- Usuario administrador por defecto (password: Admin1234!)
-- Hash SHA-256 de "Admin1234!" para prototipo (en producción usar BCrypt)
INSERT INTO usuario (nombre, email, password_hash, rol) VALUES
('Administrador', 'admin@spaeb.com',
 SHA2('Admin1234!', 256), 'ADMINISTRADOR'),
('Analista Contable', 'analista@spaeb.com',
 SHA2('Analista1!', 256), 'ANALISTA'),
('Auditor Interno', 'auditor@spaeb.com',
 SHA2('Auditor1!', 256), 'AUDITOR');

-- Entidades bancarias de ejemplo
INSERT INTO entidad_bancaria (nombre, codigo_parseo, descripcion) VALUES
('Banco Nación Argentina',   'BNA',    'Banco de la Nación Argentina - Extracto estándar'),
('Banco Galicia',            'GALICIA','Banco Galicia - Formato PDF propio'),
('Tarjeta Visa / Prisma',    'VISA',   'Resumen de tarjeta Visa emitido por Prisma');

-- Columnas contables estándar
INSERT INTO columna_contable (nombre, descripcion, tipo_imputacion) VALUES
('Impuestos y Retenciones',  'IIBB, ganancias, IVA retenido, percepciones', 'DISCRIMINADO'),
('Comisiones Bancarias',     'Comisiones por mantenimiento, transferencias, etc.', 'TOTAL'),
('Transferencias Recibidas', 'Acreditaciones por transferencia de terceros', 'DISCRIMINADO'),
('Débitos Automáticos',      'Pagos automáticos de servicios', 'DISCRIMINADO'),
('Pagos con Tarjeta',        'Consumos y pagos realizados con tarjeta', 'DISCRIMINADO'),
('Acreditaciones Varias',    'Otros créditos no clasificados en categorías específicas', 'TOTAL'),
('Gastos Bancarios',         'Gastos de administración y operativos del banco', 'TOTAL');

-- Criterios de clasificación iniciales (patrones de texto)
INSERT INTO criterio_clasificacion (patron_texto, id_columna_contable, prioridad) VALUES
('IIBB',                    1, 10),
('PERCEPCION',              1, 10),
('RETENCION',               1, 10),
('GANANCIAS',               1, 10),
('COMISION',                2, 20),
('MANTENIMIENTO',           2, 20),
('TRANSFERENCIA RECIBIDA',  3, 30),
('ACREDITACION TRF',        3, 30),
('DEBITO AUTOMATICO',       4, 40),
('PAGO AUTOMATICO',         4, 40),
('CONSUMO',                 5, 50),
('COMPRA',                  5, 50),
('GASTOS ADMINISTRACION',   7, 70),
('COSTO OPERATIVO',         7, 70);

-- Criterios con expresión regular
INSERT INTO criterio_clasificacion (regex, id_columna_contable, prioridad) VALUES
('.*IIBB.*|.*ING.?BRUT.*',              1, 5),
('.*COMI[SZ]ION.*',                     2, 15),
('.*TRF\\s?REC.*|.*TRANSFERENCIA.*IN.*', 3, 25),
('.*DEB\\s?AUT.*',                      4, 35),
('.*VISA.*|.*MASTER.*|.*CABAL.*',       5, 45);
