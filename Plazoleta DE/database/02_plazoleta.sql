-- Base de datos del microservicio de PLAZOLETA (MySQL 8)
CREATE DATABASE IF NOT EXISTS plazoleta_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE plazoleta_db;

CREATE TABLE IF NOT EXISTS categorias (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre      VARCHAR(100) NOT NULL UNIQUE,
    descripcion VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS restaurantes (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre         VARCHAR(255) NOT NULL,
    nit            VARCHAR(255) NOT NULL UNIQUE,
    direccion      VARCHAR(255) NOT NULL,
    telefono       VARCHAR(13)  NOT NULL,
    url_logo       VARCHAR(500) NOT NULL,
    id_propietario BIGINT       NOT NULL   -- referencia logica al usuario (otro microservicio)
);

CREATE TABLE IF NOT EXISTS platos (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre         VARCHAR(255) NOT NULL,
    precio         INT          NOT NULL,
    descripcion    VARCHAR(500) NOT NULL,
    url_imagen     VARCHAR(500) NOT NULL,
    id_categoria   BIGINT       NOT NULL,
    id_restaurante BIGINT       NOT NULL,
    activo         BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_platos_categoria   FOREIGN KEY (id_categoria)   REFERENCES categorias (id),
    CONSTRAINT fk_platos_restaurante FOREIGN KEY (id_restaurante) REFERENCES restaurantes (id)
);

CREATE TABLE IF NOT EXISTS pedidos (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_cliente     BIGINT      NOT NULL,   -- referencia logica al usuario
    id_restaurante BIGINT      NOT NULL,
    fecha          DATETIME(6) NOT NULL,
    estado         VARCHAR(20) NOT NULL,   -- PENDIENTE, EN_PREPARACION, LISTO, ENTREGADO, CANCELADO
    id_chef        BIGINT NULL,            -- empleado asignado
    pin            VARCHAR(6) NULL,        -- PIN de entrega (se genera al marcar LISTO)
    CONSTRAINT fk_pedidos_restaurante FOREIGN KEY (id_restaurante) REFERENCES restaurantes (id)
);

CREATE TABLE IF NOT EXISTS pedidos_platos (
    id_pedido BIGINT NOT NULL,
    id_plato  BIGINT NOT NULL,
    cantidad  INT    NOT NULL,
    PRIMARY KEY (id_pedido, id_plato),
    CONSTRAINT fk_pp_pedido FOREIGN KEY (id_pedido) REFERENCES pedidos (id),
    CONSTRAINT fk_pp_plato  FOREIGN KEY (id_plato)  REFERENCES platos (id)
);

CREATE TABLE IF NOT EXISTS restaurante_empleado (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_restaurante BIGINT NOT NULL,
    id_empleado    BIGINT NOT NULL UNIQUE,  -- un empleado pertenece a un solo restaurante
    CONSTRAINT fk_re_restaurante FOREIGN KEY (id_restaurante) REFERENCES restaurantes (id)
);

INSERT IGNORE INTO categorias (nombre, descripcion) VALUES
    ('Entradas',      'Platos para empezar'),
    ('Platos fuertes','Platos principales'),
    ('Postres',       'Dulces y postres'),
    ('Bebidas',       'Jugos, gaseosas y bebidas');
