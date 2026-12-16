-- Script de Base de Datos - Tostaduría y Tienda de Café Bruma Austral
-- Motor: MySQL 8.x (Normalizado hasta 3FN)

CREATE DATABASE IF NOT EXISTS bruma_austral
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE bruma_austral;

-- Limpieza previa si se vuelve a ejecutar
DROP TABLE IF EXISTS pedidos_capsulas;
DROP TABLE IF EXISTS pedidos_molido;
DROP TABLE IF EXISTS pedidos_grano;
DROP TABLE IF EXISTS pedidos;
DROP TABLE IF EXISTS clientes;

-- Entidad relacionada: Cliente (C4)
CREATE TABLE clientes (
    rut VARCHAR(12) NOT NULL,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono VARCHAR(9) NOT NULL,
    correo VARCHAR(100) NOT NULL,
    PRIMARY KEY (rut)
) ENGINE=InnoDB;

-- Entidad principal: Pedido de café (C1, C5, C6)
CREATE TABLE pedidos (
    codigo VARCHAR(10) NOT NULL,
    tipo_pedido ENUM('GRANO', 'MOLIDO', 'CAPSULAS') NOT NULL,
    nombre_variedad VARCHAR(60) NOT NULL,
    origen ENUM('Colombia', 'Brasil', 'Etiopía', 'Perú', 'Guatemala') NOT NULL,
    intensidad INT NOT NULL,
    estado ENUM('Recibido', 'En preparación', 'Listo', 'Entregado') NOT NULL DEFAULT 'Recibido',
    cliente_rut VARCHAR(12) NOT NULL,
    PRIMARY KEY (codigo),
    CONSTRAINT fk_pedidos_cliente
        FOREIGN KEY (cliente_rut) REFERENCES clientes(rut)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB;

-- Subtipo 1: Café en grano
CREATE TABLE pedidos_grano (
    codigo VARCHAR(10) NOT NULL,
    peso_gramos INT NOT NULL,
    nivel_tueste ENUM('Claro', 'Medio', 'Oscuro') NOT NULL,
    PRIMARY KEY (codigo),
    CONSTRAINT fk_grano_pedido
        FOREIGN KEY (codigo) REFERENCES pedidos(codigo)
        ON DELETE CASCADE
) ENGINE=InnoDB;

-- Subtipo 2: Café molido
CREATE TABLE pedidos_molido (
    codigo VARCHAR(10) NOT NULL,
    cantidad_bolsas INT NOT NULL,
    tipo_molienda ENUM('Espresso', 'Filtrado', 'Prensa francesa', 'Moka') NOT NULL,
    PRIMARY KEY (codigo),
    CONSTRAINT fk_molido_pedido
        FOREIGN KEY (codigo) REFERENCES pedidos(codigo)
        ON DELETE CASCADE
) ENGINE=InnoDB;

-- Subtipo 3: Cápsulas
CREATE TABLE pedidos_capsulas (
    codigo VARCHAR(10) NOT NULL,
    cantidad_cajas INT NOT NULL,
    compatibilidad ENUM('Nespresso', 'Dolce Gusto', 'Compostable Pro') NOT NULL,
    PRIMARY KEY (codigo),
    CONSTRAINT fk_capsulas_pedido
        FOREIGN KEY (codigo) REFERENCES pedidos(codigo)
        ON DELETE CASCADE
) ENGINE=InnoDB;

-- Datos ficticios iniciales (C8)
INSERT INTO clientes (rut, nombre_completo, telefono, correo) VALUES
('18452310-4', 'Camila Rojas Valdivia', '987654321', 'camila.rojas@correo.cl'),
('19334120-K', 'Matías Soto Paredes', '912345678', 'matias.soto@correo.cl'),
('17654890-2', 'Valentina Muñoz Lagos', '955443322', 'valentina.munoz@correo.cl');

INSERT INTO pedidos (codigo, tipo_pedido, nombre_variedad, origen, intensidad, estado, cliente_rut) VALUES
('CAF-1001', 'GRANO', 'Andes Reserva', 'Colombia', 7, 'Recibido', '18452310-4'),
('CAF-1002', 'MOLIDO', 'Selva Negra', 'Brasil', 8, 'En preparación', '18452310-4'),
('CAF-1003', 'CAPSULAS', 'Amanecer Etíope', 'Etiopía', 5, 'Listo', '19334120-K'),
('CAF-1004', 'GRANO', 'Altura Inca', 'Perú', 6, 'Entregado', '17654890-2');

INSERT INTO pedidos_grano (codigo, peso_gramos, nivel_tueste) VALUES
('CAF-1001', 500, 'Oscuro'),
('CAF-1004', 1000, 'Medio');

INSERT INTO pedidos_molido (codigo, cantidad_bolsas, tipo_molienda) VALUES
('CAF-1002', 3, 'Espresso');

INSERT INTO pedidos_capsulas (codigo, cantidad_cajas, compatibilidad) VALUES
('CAF-1003', 4, 'Compostable Pro');
