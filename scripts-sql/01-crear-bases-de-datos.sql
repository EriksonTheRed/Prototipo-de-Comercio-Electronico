-- Bases de datos para el sistema de comercio electrónico
-- Boleta: 2021630081

CREATE DATABASE IF NOT EXISTS t92021630081bdgu;
USE t92021630081bdgu;

CREATE TABLE IF NOT EXISTS usuarios (
  id_usuario INT AUTO_INCREMENT PRIMARY KEY,
  email VARCHAR(100) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  nombre VARCHAR(100) NOT NULL,
  apellido_paterno VARCHAR(100) NOT NULL,
  apellido_materno VARCHAR(100),
  fecha_nacimiento DATETIME NOT NULL,
  telefono BIGINT,
  genero CHAR(1),
  token VARCHAR(50)
);

CREATE TABLE IF NOT EXISTS fotos_usuarios (
  id_foto INT AUTO_INCREMENT PRIMARY KEY,
  id_usuario INT NOT NULL,
  fotografia LONGBLOB,
  FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario) ON DELETE CASCADE
);

CREATE DATABASE IF NOT EXISTS t92021630081bdga;
USE t92021630081bdga;

CREATE TABLE IF NOT EXISTS stock (
  id_articulo INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(100) NOT NULL,
  descripcion TEXT,
  precio DECIMAL(10,2) NOT NULL
);

CREATE TABLE IF NOT EXISTS fotos_articulos (
  id_foto INT AUTO_INCREMENT PRIMARY KEY,
  id_articulo INT NOT NULL,
  fotografia LONGBLOB,
  FOREIGN KEY (id_articulo) REFERENCES stock(id_articulo) ON DELETE CASCADE
);

CREATE DATABASE IF NOT EXISTS t92021630081bdgc;
USE t92021630081bdgc;

CREATE TABLE IF NOT EXISTS stock (
  id_articulo INT PRIMARY KEY,
  cantidad INT NOT NULL DEFAULT 0,
  UNIQUE KEY (id_articulo)
);

CREATE TABLE IF NOT EXISTS carrito_compra (
  id_usuario INT NOT NULL,
  id_articulo INT NOT NULL,
  cantidad INT NOT NULL DEFAULT 0,
  PRIMARY KEY (id_usuario, id_articulo),
  UNIQUE KEY (id_usuario, id_articulo)
);