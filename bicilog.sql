CREATE DATABASE IF NOT EXISTS bicilog
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_spanish_ci;

USE bicilog;


CREATE USER IF NOT EXISTS 'alumno_java'@'localhost' IDENTIFIED BY 'Doppv';
ALTER USER 'alumno_java'@'localhost' IDENTIFIED BY 'Doppv';
GRANT SELECT, INSERT, UPDATE, DELETE ON bicilog.* TO 'alumno_java'@'localhost';

-- 1. REMITENTE
CREATE TABLE IF NOT EXISTS remitente (
                                         codigo_remitente CHAR(8) NOT NULL,
                                         nombre VARCHAR(60) NOT NULL,
                                         apellido VARCHAR(60) NULL,
                                         telefono VARCHAR(20) NULL,
                                         correo VARCHAR(100) NOT NULL,
                                         direccion VARCHAR(150) NULL,
                                         CONSTRAINT pk_remitente PRIMARY KEY (codigo_remitente),
                                         CONSTRAINT ck_codigo_remitente
                                             CHECK (codigo_remitente REGEXP '^ENT-[0-9]{4}$')
) ENGINE=InnoDB;


CREATE TABLE IF NOT EXISTS orden_envio (
                                           codigo CHAR(8) NOT NULL,
                                           descripcion VARCHAR(150) NOT NULL,
                                           cantidad_envios TINYINT UNSIGNED NOT NULL,
                                           estado VARCHAR(20) NOT NULL DEFAULT 'Pendiente',
                                           tipo VARCHAR(30) NOT NULL,
                                           codigo_remitente CHAR(8) NOT NULL,
                                           CONSTRAINT pk_orden_envio PRIMARY KEY (codigo),
                                           CONSTRAINT fk_orden_remitente
                                               FOREIGN KEY (codigo_remitente)
                                                   REFERENCES remitente(codigo_remitente),
                                           CONSTRAINT ck_codigo_envio
                                               CHECK (codigo REGEXP '^ENV-[0-9]{4}$'),
                                           CONSTRAINT ck_cantidad_envios
                                               CHECK (cantidad_envios BETWEEN 1 AND 100),
                                           CONSTRAINT ck_estado
                                               CHECK (estado IN ('Pendiente', 'En proceso', 'Finalizada')),
                                           CONSTRAINT ck_tipo
                                               CHECK (tipo IN ('EnvioDocumentos', 'EnvioPaquetes'))
) ENGINE=InnoDB;


CREATE TABLE IF NOT EXISTS envio_documentos (
                                                codigo CHAR(8) NOT NULL,
                                                kilometro SMALLINT UNSIGNED NOT NULL,
                                                prioridad BOOLEAN NOT NULL,
                                                CONSTRAINT pk_envio_documentos PRIMARY KEY (codigo),
                                                CONSTRAINT fk_documentos_orden
                                                    FOREIGN KEY (codigo)
                                                        REFERENCES orden_envio(codigo)
                                                        ON DELETE CASCADE,
                                                CONSTRAINT ck_kilometro
                                                    CHECK (kilometro BETWEEN 1 AND 500)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS envio_paquetes (
                                              codigo CHAR(8) NOT NULL,
                                              tamano BOOLEAN NOT NULL,
                                              proteccion BOOLEAN NOT NULL,
                                              CONSTRAINT pk_envio_paquetes PRIMARY KEY (codigo),
                                              CONSTRAINT fk_paquetes_orden
                                                  FOREIGN KEY (codigo)
                                                      REFERENCES orden_envio(codigo)
                                                      ON DELETE CASCADE
) ENGINE=InnoDB;

INSERT IGNORE INTO remitente
(codigo_remitente, nombre, apellido, telefono, correo, direccion)
VALUES
    ('ENT-0001', 'Juan', 'Perez', '912345678', 'juan@test.cl', 'Santiago'),
    ('ENT-0002', 'Maria', 'Gonzalez', '923456789', 'maria@test.cl', 'Providencia'),
    ('ENT-0003', 'Carlos', 'Rodriguez', '934567890', 'carlos@test.cl', 'Maipu');

INSERT IGNORE INTO orden_envio
(codigo, descripcion, cantidad_envios, estado, tipo, codigo_remitente)
VALUES
    ('ENV-0001', 'Envio de documentos urgentes', 2, 'Pendiente', 'EnvioDocumentos', 'ENT-0001'),
    ('ENV-0002', 'Envio de documentos normales', 1, 'En proceso', 'EnvioDocumentos', 'ENT-0002'),
    ('ENV-0003', 'Envio de paquetes medianos', 3, 'Pendiente', 'EnvioPaquetes', 'ENT-0001'),
    ('ENV-0004', 'Envio de paquete pequeno', 1, 'Finalizada', 'EnvioPaquetes', 'ENT-0003');

INSERT IGNORE INTO envio_documentos (codigo, kilometro, prioridad)
SELECT o.codigo,
       CASE o.codigo WHEN 'ENV-0001' THEN 10 WHEN 'ENV-0002' THEN 20 END,
       CASE o.codigo WHEN 'ENV-0001' THEN 1 WHEN 'ENV-0002' THEN 0 END
FROM orden_envio o
WHERE o.codigo IN ('ENV-0001', 'ENV-0002')
  AND o.tipo = 'EnvioDocumentos';

INSERT IGNORE INTO envio_paquetes (codigo, tamano, proteccion)
SELECT o.codigo,
       CASE o.codigo WHEN 'ENV-0003' THEN 1 WHEN 'ENV-0004' THEN 0 END,
       CASE o.codigo WHEN 'ENV-0003' THEN 1 WHEN 'ENV-0004' THEN 0 END
FROM orden_envio o
WHERE o.codigo IN ('ENV-0003', 'ENV-0004')
  AND o.tipo = 'EnvioPaquetes';

SHOW TABLES;
SELECT * FROM remitente ORDER BY codigo_remitente;
SELECT * FROM orden_envio ORDER BY codigo;
SELECT * FROM envio_documentos ORDER BY codigo;
SELECT * FROM envio_paquetes ORDER BY codigo;
