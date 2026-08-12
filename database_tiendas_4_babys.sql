-- Esquema de la aplicación Tiendas 4 Babys.
-- Se puede ejecutar varias veces: las tablas se crean solo si no existen y
-- los datos de prueba usan validaciones para evitar registros duplicados.
CREATE DATABASE IF NOT EXISTS tiendas_4_babys
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE tiendas_4_babys;

-- Catálogo de productos e inventario disponible para la venta.
CREATE TABLE IF NOT EXISTS productos (
  id INT PRIMARY KEY,
  nombre VARCHAR(120) NOT NULL,
  categoria VARCHAR(80) NOT NULL,
  precio DECIMAL(10, 2) NOT NULL,
  stock INT NOT NULL,
  color VARCHAR(40) NOT NULL
);

-- Datos de contacto y última compra registrada de cada cliente.
CREATE TABLE IF NOT EXISTS clientes (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(120) NOT NULL,
  telefono VARCHAR(40) NOT NULL,
  direccion VARCHAR(180) NOT NULL,
  rfc VARCHAR(20) NOT NULL,
  ultima_compra VARCHAR(120) NOT NULL
);

-- Proveedores y el tipo de producto que suministran principalmente.
CREATE TABLE IF NOT EXISTS proveedores (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(120) NOT NULL,
  direccion VARCHAR(180) NOT NULL,
  rfc VARCHAR(20) NOT NULL,
  producto_principal VARCHAR(120) NOT NULL
);

-- Personal de la tienda, su función, nivel de acceso y turno de trabajo.
CREATE TABLE IF NOT EXISTS empleados (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(120) NOT NULL,
  funcion VARCHAR(80) NOT NULL,
  acceso VARCHAR(120) NOT NULL,
  turno VARCHAR(50) NOT NULL
);

-- Encabezado de cada venta: conserva el folio, cliente, importes, estado y fecha.
CREATE TABLE IF NOT EXISTS ventas (
  id INT AUTO_INCREMENT PRIMARY KEY,
  folio VARCHAR(30) NOT NULL,
  cliente VARCHAR(120) NOT NULL,
  subtotal DECIMAL(10, 2) NOT NULL DEFAULT 0,
  descuento DECIMAL(10, 2) NOT NULL DEFAULT 0,
  total DECIMAL(10, 2) NOT NULL,
  estado VARCHAR(40) NOT NULL,
  fecha DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Renglones de una venta. Cada detalle relaciona una venta con un producto.
-- venta_id -> ventas.id: al eliminar la venta, sus detalles se eliminan en cascada.
-- producto_id -> productos.id: el producto debe existir en el catálogo.
CREATE TABLE IF NOT EXISTS venta_detalles (
  id INT AUTO_INCREMENT PRIMARY KEY,
  venta_id INT NOT NULL,
  producto_id INT NOT NULL,
  producto_nombre VARCHAR(120) NOT NULL,
  cantidad INT NOT NULL,
  precio_unitario DECIMAL(10, 2) NOT NULL,
  importe DECIMAL(10, 2) NOT NULL,
  CONSTRAINT fk_detalle_venta
    FOREIGN KEY (venta_id) REFERENCES ventas(id)
    ON DELETE CASCADE,
  CONSTRAINT fk_detalle_producto
    FOREIGN KEY (producto_id) REFERENCES productos(id)
);

-- Datos de prueba del catálogo. INSERT IGNORE evita duplicar las claves de producto.
INSERT IGNORE INTO productos(id, nombre, categoria, precio, stock, color) VALUES
(1, 'Panales etapa 4', 'Bebe', 189.90, 42, 'Verde'),
(2, 'Toallitas humedas', 'Higiene', 36.50, 80, 'Rojo'),
(3, 'Formula infantil', 'Alimento', 275.00, 22, 'Blanco'),
(4, 'Biberon anticolic', 'Accesorios', 92.00, 35, 'Rojo'),
(5, 'Shampoo suave', 'Higiene', 64.90, 28, 'Verde'),
(6, 'Papilla surtida', 'Alimento', 24.50, 70, 'Blanco');

-- Datos de prueba de clientes; cada inserción se omite si el RFC ya existe.
INSERT INTO clientes(nombre, telefono, direccion, rfc, ultima_compra)
SELECT 'Mariana Lopez', '555-218-4490', 'Av. Central 120', 'LOMM920314AB1', 'Panales y toallitas'
WHERE NOT EXISTS (SELECT 1 FROM clientes WHERE rfc = 'LOMM920314AB1');

INSERT INTO clientes(nombre, telefono, direccion, rfc, ultima_compra)
SELECT 'Carlos Ruiz', '555-714-9201', 'Calle Norte 45', 'RUCC870921CD2', 'Formula infantil'
WHERE NOT EXISTS (SELECT 1 FROM clientes WHERE rfc = 'RUCC870921CD2');

INSERT INTO clientes(nombre, telefono, direccion, rfc, ultima_compra)
SELECT 'Paola Hernandez', '555-102-8337', 'Privada Sol 18', 'HEPP950206EF3', 'Biberon anticolic'
WHERE NOT EXISTS (SELECT 1 FROM clientes WHERE rfc = 'HEPP950206EF3');

-- Datos de prueba de proveedores; cada inserción se omite si el RFC ya existe.
INSERT INTO proveedores(nombre, direccion, rfc, producto_principal)
SELECT 'Baby Max Distribuciones', 'Bodega 8, Parque Industrial', 'BMD140812K91', 'Panales'
WHERE NOT EXISTS (SELECT 1 FROM proveedores WHERE rfc = 'BMD140812K91');

INSERT INTO proveedores(nombre, direccion, rfc, producto_principal)
SELECT 'Dulce Bebe Mayorista', 'Av. Comercio 225', 'DBM170603P22', 'Formula infantil'
WHERE NOT EXISTS (SELECT 1 FROM proveedores WHERE rfc = 'DBM170603P22');

INSERT INTO proveedores(nombre, direccion, rfc, producto_principal)
SELECT 'Higiene Kids', 'Calle Limpia 77', 'HKI190401M45', 'Toallitas y shampoo'
WHERE NOT EXISTS (SELECT 1 FROM proveedores WHERE rfc = 'HKI190401M45');

-- Datos de prueba de empleados; cada inserción se omite si el nombre ya existe.
INSERT INTO empleados(nombre, funcion, acceso, turno)
SELECT 'Ana Torres', 'Cajera', 'Ventas e inventario', 'Matutino'
WHERE NOT EXISTS (SELECT 1 FROM empleados WHERE nombre = 'Ana Torres');

INSERT INTO empleados(nombre, funcion, acceso, turno)
SELECT 'Luis Mendoza', 'Encargado', 'Administrador', 'Vespertino'
WHERE NOT EXISTS (SELECT 1 FROM empleados WHERE nombre = 'Luis Mendoza');

INSERT INTO empleados(nombre, funcion, acceso, turno)
SELECT 'Sofia Garcia', 'Almacen', 'Inventario', 'Mixto'
WHERE NOT EXISTS (SELECT 1 FROM empleados WHERE nombre = 'Sofia Garcia');

-- Datos de prueba de ventas; cada inserción se omite si el folio ya existe.
INSERT INTO ventas(folio, cliente, subtotal, descuento, total, estado)
SELECT 'BB-1024', 'Mostrador', 428.30, 0.00, 428.30, 'Pagada'
WHERE NOT EXISTS (SELECT 1 FROM ventas WHERE folio = 'BB-1024');

INSERT INTO ventas(folio, cliente, subtotal, descuento, total, estado)
SELECT 'BB-1025', 'Mariana Lopez', 226.40, 0.00, 226.40, 'Pagada'
WHERE NOT EXISTS (SELECT 1 FROM ventas WHERE folio = 'BB-1025');

INSERT INTO ventas(folio, cliente, subtotal, descuento, total, estado)
SELECT 'BB-1026', 'Carlos Ruiz', 275.00, 0.00, 275.00, 'Preparando'
WHERE NOT EXISTS (SELECT 1 FROM ventas WHERE folio = 'BB-1026');
