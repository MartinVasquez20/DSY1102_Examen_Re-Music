DROP DATABASE IF EXISTS remusic;
CREATE DATABASE remusic CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE remusic;

CREATE TABLE tipo_disco (
    id_tipo INT NOT NULL,
    descripcion VARCHAR (50) NOT NULL,
    CONSTRAINT pk_tipo_disco PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_disco_descripcion UNIQUE (descripcion)
);

CREATE TABLE consignador (
    rut VARCHAR(10) NOT NULL,
    nombre VARCHAR(60) NOT NULL,
    telefono VARCHAR(10) NOT NULL,
    CONSTRAINT pk_consignador PRIMARY KEY (rut)
);

CREATE TABLE disco (
    codigo VARCHAR(10) NOT NULL,
    id_tipo INT NOT NULL,
    rut_consignador VARCHAR(10) NOT NULL,
    titulo VARCHAR(60) NOT NULL,
    artista VARCHAR(60) NOT NULL,
    anio_edicion INT NOT NULL,
    condicion VARCHAR(60) NOT NULL,
    estado VARCHAR(60) NOT NULL,
    cantidad_pistas INT,
    caratula_original BOOLEAN,
    cantidad_cds INT,
    incluye_libreto BOOLEAN,
    numerado BOOLEAN,
    CONSTRAINT pk_disco PRIMARY KEY (codigo),
    CONSTRAINT fk_disco_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_disco (id_tipo),
    CONSTRAINT fk_disco_consignador FOREIGN KEY (rut_consignador) REFERENCES consignador (rut),
    CONSTRAINT ck_disco_anio CHECK (anio_edicion >= 1982),
    CONSTRAINT ck_disco_condicion CHECK (condicion IN ('Como nuevo','Muy bueno','Bueno','Regular')),
    CONSTRAINT ck_disco_estado CHECK (estado IN ('Recibido','En revisión','A la venta','Vendido'))
);

INSERT INTO tipo_disco (id_tipo, descripcion) VALUES
(1, 'CD estándar'),
(2, 'Edición especial'),
(3, 'Box set');
