CREATE DATABASE IF NOT EXISTS friocafe_rent CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE friocafe_rent;

-- Tabla Entidad Relacionada (1)
CREATE TABLE cliente (
    rut VARCHAR(12) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    telefono VARCHAR(9) NOT NULL
);

-- Tabla Principal con Herencia (limpia para consultas rápidas)
CREATE TABLE equipo_arriendo (
    codigo VARCHAR(8) PRIMARY KEY,
    tipo_equipo ENUM('CONGELADOR', 'CAFETERA') NOT NULL,
    marca VARCHAR(50) NOT NULL,
    modelo VARCHAR(50) NOT NULL,
    dias_arriendo INT NOT NULL,
    estado ENUM('DISPONIBLE', 'ARRENDADO', 'EN_MANTENCION', 'DEVUELTO') NOT NULL DEFAULT 'DISPONIBLE',
    rut_cliente VARCHAR(12) NOT NULL,

    -- Atributos propios de CongeladorBebidas (NULL si es CAFETERA)
    capacidad_litros INT NULL,
    tipo_puerta ENUM('VIDRIO', 'SOLIDA') NULL,

    -- Atributos propios de MaquinaCafe (NULL si es CONGELADOR)
    cantidad_boquillas INT NULL,
    molinillo_integrado BOOLEAN NULL,

    CONSTRAINT fk_equipo_cliente FOREIGN KEY (rut_cliente)
        REFERENCES cliente(rut) ON UPDATE CASCADE ON DELETE RESTRICT
);