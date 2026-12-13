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

USE remusic;

INSERT INTO consignador (rut, nombre, telefono) VALUES
('12345678-5', 'Camila Rojas',     '912345678'),
('11222333-4', 'Matías Fuentes',   '987654321'),
('9876543-2',  'Valentina Soto',   '955512345');

INSERT INTO disco (codigo, id_tipo, rut_consignador, titulo, artista, anio_edicion,
                   condicion, estado, cantidad_pistas, caratula_original,
                   cantidad_cds, incluye_libreto, numerado) VALUES
('CD-00001', 1, '12345678-5', 'Thriller',                  'Michael Jackson',  1982, 'Como nuevo', 'A la venta',  9,  TRUE,  NULL, NULL, NULL),
('CD-00002', 1, '12345678-5', 'Nevermind',                 'Nirvana',          1991, 'Muy bueno',  'A la venta',  13, TRUE,  NULL, NULL, NULL),
('CD-00003', 1, '11222333-4', 'The Joshua Tree',           'U2',               1987, 'Bueno',      'En revisión', 11, TRUE,  NULL, NULL, NULL),
('CD-00004', 1, '11222333-4', 'Appetite for Destruction',  'Guns N'' Roses',   1987, 'Regular',    'Recibido',    12, FALSE, NULL, NULL, NULL),
('CD-00005', 1, '9876543-2',  'Random Access Memories',    'Daft Punk',        2013, 'Como nuevo', 'A la venta',  13, TRUE,  NULL, NULL, NULL),
('CD-00006', 1, '11222333-4', 'Dookie',                    'Green Day',        1994, 'Muy bueno',  'Vendido',     15, TRUE,  NULL, NULL, NULL);

INSERT INTO disco (codigo, id_tipo, rut_consignador, titulo, artista, anio_edicion,
                   condicion, estado, cantidad_pistas, caratula_original,
                   cantidad_cds, incluye_libreto, numerado) VALUES
('ED-00001', 2, '12345678-5', 'Thriller 25 (Edición especial)',      'Michael Jackson', 2008, 'Como nuevo', 'A la venta', NULL, NULL, 3, TRUE,  NULL),
('ED-00002', 2, '9876543-2',  'The Joshua Tree (Edición especial)',  'U2',              2007, 'Muy bueno',  'Recibido',   NULL, NULL, 4, FALSE, NULL);

INSERT INTO disco (codigo, id_tipo, rut_consignador, titulo, artista, anio_edicion,
                   condicion, estado, cantidad_pistas, caratula_original,
                   cantidad_cds, incluye_libreto, numerado) VALUES
('BX-00001', 3, '12345678-5', 'Genesis 1976-1982',     'Genesis',        2007, 'Como nuevo', 'A la venta',  NULL, NULL, 6,  NULL, TRUE),
('BX-00002', 3, '11222333-4', 'The Studio Collection', 'Depeche Mode',   2006, 'Bueno',      'En revisión', NULL, NULL, 10, NULL, FALSE);


SELECT d.codigo, t.descripcion AS tipo, d.titulo, d.artista, d.anio_edicion,
       d.condicion, d.estado, c.nombre AS consignador
FROM disco d
         JOIN tipo_disco t ON t.id_tipo = d.id_tipo
         JOIN consignador c ON c.rut = d.rut_consignador
ORDER BY d.codigo;