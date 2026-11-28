-- Base de datos del microservicio de USUARIOS (MySQL 8)
CREATE DATABASE IF NOT EXISTS plazoleta_usuarios CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE plazoleta_usuarios;

CREATE TABLE IF NOT EXISTS roles (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre      VARCHAR(30)  NOT NULL UNIQUE,
    descripcion VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS usuarios (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre           VARCHAR(255) NOT NULL,
    apellido         VARCHAR(255) NOT NULL,
    numero_documento VARCHAR(255) NOT NULL UNIQUE,
    celular          VARCHAR(13)  NOT NULL,
    fecha_nacimiento DATE,
    correo           VARCHAR(255) NOT NULL UNIQUE,
    clave            VARCHAR(255) NOT NULL,
    id_rol           BIGINT       NOT NULL,
    CONSTRAINT fk_usuarios_rol FOREIGN KEY (id_rol) REFERENCES roles (id)
);

INSERT IGNORE INTO roles (nombre, descripcion) VALUES
    ('ADMINISTRADOR', 'Rol administrador'),
    ('PROPIETARIO',   'Rol propietario'),
    ('EMPLEADO',      'Rol empleado'),
    ('CLIENTE',       'Rol cliente');
-- El administrador inicial (admin@plazoleta.com) lo crea la aplicacion al arrancar (clave cifrada con bcrypt).
