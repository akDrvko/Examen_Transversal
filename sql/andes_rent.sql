DROP DATABASE IF EXISTS andes_rent;
CREATE DATABASE andes_rent CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE andes_rent;

CREATE TABLE cliente (
      rut             VARCHAR(10)  NOT NULL,
      nombre_completo VARCHAR(100) NOT NULL,
      telefono        CHAR(9)      NOT NULL,
      CONSTRAINT pk_cliente PRIMARY KEY (rut),
      CONSTRAINT ck_cliente_telefono CHECK (telefono REGEXP '^[0-9]{9}$')
    ) ENGINE = InnoDB;

CREATE TABLE arriendo (
        codigo        VARCHAR(8)       NOT NULL,
         marca         VARCHAR(50)      NOT NULL,
        modelo        VARCHAR(50)      NOT NULL,
        dias_arriendo TINYINT UNSIGNED NOT NULL,
        estado        VARCHAR(10)      NOT NULL DEFAULT 'Reservado',
         rut_cliente   VARCHAR(10)      NOT NULL,
         CONSTRAINT pk_arriendo PRIMARY KEY (codigo),
        CONSTRAINT fk_arriendo_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente (rut),
        CONSTRAINT ck_arriendo_codigo CHECK (codigo REGEXP '^(CAR|BIC|KAY)-[0-9]{4}$'),
    CONSTRAINT ck_arriendo_dias   CHECK (dias_arriendo BETWEEN 1 AND 30),
    CONSTRAINT ck_arriendo_estado CHECK (estado IN ('Reservado', 'En uso', 'Devuelto'))
) ENGINE = InnoDB;

CREATE TABLE carpa (
        codigo             VARCHAR(8)       NOT NULL,
        capacidad_personas TINYINT UNSIGNED NOT NULL,
        temporada          VARCHAR(20)      NOT NULL,
        CONSTRAINT pk_carpa PRIMARY KEY (codigo),
        CONSTRAINT fk_carpa_arriendo FOREIGN KEY (codigo) REFERENCES arriendo (codigo)
         ON DELETE CASCADE,
        CONSTRAINT ck_carpa_capacidad CHECK (capacidad_personas BETWEEN 1 AND 8),
        CONSTRAINT ck_carpa_temporada CHECK (temporada IN ('Verano', 'Tres estaciones', 'Invierno'))
) ENGINE = InnoDB;

CREATE TABLE bicicleta (
         codigo         VARCHAR(8)       NOT NULL,
         tamano_aro     TINYINT UNSIGNED NOT NULL,
         tipo_bicicleta VARCHAR(10)      NOT NULL,
         CONSTRAINT pk_bicicleta PRIMARY KEY (codigo),
         CONSTRAINT fk_bicicleta_arriendo FOREIGN KEY (codigo) REFERENCES arriendo (codigo)
            ON DELETE CASCADE,
         CONSTRAINT ck_bicicleta_aro  CHECK (tamano_aro BETWEEN 20 AND 29),
         CONSTRAINT ck_bicicleta_tipo CHECK (tipo_bicicleta IN ('Montaña', 'Ruta', 'Urbana'))
) ENGINE = InnoDB;

CREATE TABLE kayak (
        codigo           VARCHAR(8)       NOT NULL,
        cantidad_remeros TINYINT UNSIGNED NOT NULL,
        uso              VARCHAR(10)      NOT NULL,
        CONSTRAINT pk_kayak PRIMARY KEY (codigo),
        CONSTRAINT fk_kayak_arriendo FOREIGN KEY (codigo) REFERENCES arriendo (codigo)
               ON DELETE CASCADE,
         CONSTRAINT ck_kayak_remeros CHECK (cantidad_remeros BETWEEN 1 AND 3),
         CONSTRAINT ck_kayak_uso     CHECK (uso IN ('Río', 'Lago', 'Mar'))
) ENGINE = InnoDB;

INSERT INTO cliente (rut, nombre_completo, telefono) VALUES
        ('12345678-5', 'Camila Rojas Fuentes',  '912345678'),
        ('9876543-3',  'Matías Soto Herrera',   '987654321'),
        ('15432109-8', 'Valentina Muñoz Díaz',  '956781234');

INSERT INTO arriendo (codigo, marca, modelo, dias_arriendo, estado, rut_cliente) VALUES
        ('CAR-0123', 'Doite',   'Pocket 4',     3, 'Reservado', '12345678-5'),
        ('BIC-0045', 'Trek',    'Marlin 5',     2, 'En uso',    '12345678-5'),
        ('KAY-0007', 'Intex',   'Challenger K2', 1, 'Reservado', '9876543-3'),
        ('CAR-0200', 'Quechua', 'Arpenaz 6',    5, 'Devuelto',  '9876543-3');

INSERT INTO carpa (codigo, capacidad_personas, temporada) VALUES
        ('CAR-0123', 4, 'Invierno'),
        ('CAR-0200', 6, 'Verano');

INSERT INTO bicicleta (codigo, tamano_aro, tipo_bicicleta) VALUES
    ('BIC-0045', 29, 'Montaña');

INSERT INTO kayak (codigo, cantidad_remeros, uso) VALUES
    ('KAY-0007', 2, 'Lago');
