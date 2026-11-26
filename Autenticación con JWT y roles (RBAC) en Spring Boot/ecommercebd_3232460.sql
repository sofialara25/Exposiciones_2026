-- ============================================================
-- Base de datos: ecommercebd_3232460
-- Script compatible con MySQL / MySQL Workbench
-- Estructura reconstruida a partir del diagrama proporcionado.
-- ============================================================

CREATE DATABASE IF NOT EXISTS `ecommercebd_3232460`
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE `ecommercebd_3232460`;

-- Desactivar temporalmente la verificacion de claves foraneas
-- para permitir ejecutar nuevamente el script sin problemas
-- al eliminar las tablas en el orden correcto.
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS `detalles`;
DROP TABLE IF EXISTS `orden`;
DROP TABLE IF EXISTS `productos`;
DROP TABLE IF EXISTS `usuario`;

SET FOREIGN_KEY_CHECKS = 1;

-- ------------------------------------------------------------
-- Tabla: usuario
-- ------------------------------------------------------------
CREATE TABLE `usuario` (
  `id` INT(11) NOT NULL AUTO_INCREMENT,
  `direccion` VARCHAR(255) DEFAULT NULL,
  `email` VARCHAR(255) DEFAULT NULL,
  `nombre` VARCHAR(255) DEFAULT NULL,
  `password` VARCHAR(255) DEFAULT NULL,
  `rol` VARCHAR(255) DEFAULT NULL,
  `telefono` VARCHAR(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------
-- Tabla: productos
-- ------------------------------------------------------------
CREATE TABLE `productos` (
  `id` INT(11) NOT NULL AUTO_INCREMENT,
  `cantidad` INT(11) DEFAULT NULL,
  `descripcion` VARCHAR(255) DEFAULT NULL,
  `imagen` VARCHAR(255) DEFAULT NULL,
  `nombre` VARCHAR(255) DEFAULT NULL,
  `precio` DOUBLE DEFAULT NULL,
  `usuario_id` INT(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_productos_usuario_id` (`usuario_id`),
  CONSTRAINT `fk_productos_usuario`
    FOREIGN KEY (`usuario_id`) REFERENCES `usuario` (`id`)
    ON UPDATE CASCADE
    ON DELETE SET NULL
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------
-- Tabla: orden
-- ------------------------------------------------------------
CREATE TABLE `orden` (
  `id` INT(11) NOT NULL AUTO_INCREMENT,
  `fechacreacion` DATETIME(6) DEFAULT NULL,
  `numero` VARCHAR(255) DEFAULT NULL,
  `total` DOUBLE DEFAULT NULL,
  `usuario_id` INT(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_orden_usuario_id` (`usuario_id`),
  CONSTRAINT `fk_orden_usuario`
    FOREIGN KEY (`usuario_id`) REFERENCES `usuario` (`id`)
    ON UPDATE CASCADE
    ON DELETE SET NULL
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------
-- Tabla: detalles
-- ------------------------------------------------------------
CREATE TABLE `detalles` (
  `id` INT(11) NOT NULL AUTO_INCREMENT,
  `cantidad` INT(11) DEFAULT NULL,
  `nombre` VARCHAR(255) DEFAULT NULL,
  `precio` DOUBLE DEFAULT NULL,
  `total` DOUBLE DEFAULT NULL,
  `orden_id` INT(11) DEFAULT NULL,
  `producto_id` INT(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_detalles_orden_id` (`orden_id`),
  KEY `idx_detalles_producto_id` (`producto_id`),
  CONSTRAINT `fk_detalles_orden`
    FOREIGN KEY (`orden_id`) REFERENCES `orden` (`id`)
    ON UPDATE CASCADE
    ON DELETE SET NULL,
  CONSTRAINT `fk_detalles_producto`
    FOREIGN KEY (`producto_id`) REFERENCES `productos` (`id`)
    ON UPDATE CASCADE
    ON DELETE SET NULL
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- Relaciones creadas:
-- productos.usuario_id -> usuario.id
-- orden.usuario_id     -> usuario.id
-- detalles.orden_id    -> orden.id
-- detalles.producto_id -> productos.id
-- ============================================================
