-- Se borran en orden inverso a las dependencias (primero la tabla "hija")
DROP TABLE IF EXISTS socio;
DROP TABLE IF EXISTS monitor;

-- Tabla "padre": lado 1 de la relación
CREATE TABLE monitor (
                       id     INT          AUTO_INCREMENT PRIMARY KEY,
                       nombre VARCHAR(100) NOT NULL
);

-- Tabla "hija": lado N de la relación (cada socio tiene UN monitor)
CREATE TABLE socio (
                       id                INT          AUTO_INCREMENT PRIMARY KEY,  -- clave técnica: no se publica
                       codigo            VARCHAR(8)   NOT NULL,                    -- clave de negocio: se guarda como texto
                       nombre            VARCHAR(150) NOT NULL,
                       monitor_id        INT          NOT NULL,
                       fecha_alta        DATE         NOT NULL,
                       sesiones          INT          NOT NULL,
                       CONSTRAINT uq_socio_codigo UNIQUE (codigo),
    -- ON DELETE CASCADE: al borrar un monitor, la BD borra también sus socios.
    -- Sin esta cláusula, el DELETE de un monitor con socios daría un error de integridad.
                       CONSTRAINT fk_socio_monitor
                           FOREIGN KEY (monitor_id) REFERENCES monitor (id) ON DELETE CASCADE
);