package conexion;

import excepcion.PersistenciaException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class InicializadorBD {
    private static boolean inicializado;

    private InicializadorBD() {
    }

    public static void inicializar() {
        try (Connection servidor = ConexionBD.obtenerConexionServidor();
             Statement statementServidor = servidor.createStatement()) {
            statementServidor.executeUpdate("CREATE DATABASE IF NOT EXISTS tiendas_4_babys CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
        } catch (SQLException exception) {
            throw new PersistenciaException("No se pudo crear la base de datos en MySQL", exception);
        }

        try (Connection conexion = ConexionBD.obtenerConexion();
             Statement statementBD = conexion.createStatement()) {
            crearTablas(statementBD);
            insertarDatosIniciales(conexion);
            inicializado = true;
        } catch (SQLException exception) {
            throw new PersistenciaException("No se pudo inicializar las tablas de MySQL", exception);
        }
    }

    public static boolean estaInicializado() {
        return inicializado;
    }

    private static void crearTablas(Statement statement) throws SQLException {
        statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS productos (
                    id INT PRIMARY KEY,
                    nombre VARCHAR(120) NOT NULL,
                    categoria VARCHAR(80) NOT NULL,
                    precio DECIMAL(10, 2) NOT NULL,
                    stock INT NOT NULL,
                    color VARCHAR(40) NOT NULL
                )
                """);
        statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS clientes (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    nombre VARCHAR(120) NOT NULL,
                    telefono VARCHAR(40) NOT NULL,
                    direccion VARCHAR(180) NOT NULL,
                    rfc VARCHAR(20) NOT NULL,
                    ultima_compra VARCHAR(120) NOT NULL
                )
                """);
        statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS proveedores (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    nombre VARCHAR(120) NOT NULL,
                    direccion VARCHAR(180) NOT NULL,
                    rfc VARCHAR(20) NOT NULL,
                    producto_principal VARCHAR(120) NOT NULL
                )
                """);
        statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS empleados (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    nombre VARCHAR(120) NOT NULL,
                    funcion VARCHAR(80) NOT NULL,
                    acceso VARCHAR(120) NOT NULL,
                    turno VARCHAR(50) NOT NULL
                )
                """);
        statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS ventas (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    folio VARCHAR(30) NOT NULL,
                    cliente VARCHAR(120) NOT NULL,
                    subtotal DECIMAL(10, 2) NOT NULL DEFAULT 0,
                    descuento DECIMAL(10, 2) NOT NULL DEFAULT 0,
                    total DECIMAL(10, 2) NOT NULL,
                    estado VARCHAR(40) NOT NULL,
                    fecha DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
                )
                """);
        agregarColumnaSiFalta(statement, "ventas", "subtotal", "DECIMAL(10, 2) NOT NULL DEFAULT 0");
        agregarColumnaSiFalta(statement, "ventas", "descuento", "DECIMAL(10, 2) NOT NULL DEFAULT 0");
        statement.executeUpdate("""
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
                )
                """);
    }

    private static void agregarColumnaSiFalta(Statement statement, String tabla, String columna, String definicion) throws SQLException {
        try {
            statement.executeUpdate("ALTER TABLE " + tabla + " ADD COLUMN " + columna + " " + definicion);
        } catch (SQLException exception) {
            if (!"42S21".equals(exception.getSQLState()) && exception.getErrorCode() != 1060) {
                throw exception;
            }
        }
    }

    private static void insertarDatosIniciales(Connection conexion) throws SQLException {
        if (tablaVacia(conexion, "productos")) {
            insertar(conexion, "INSERT INTO productos(id, nombre, categoria, precio, stock, color) VALUES (?, ?, ?, ?, ?, ?)",
                    new Object[][]{
                            {1, "Panales etapa 4", "Bebe", 189.90, 42, "Verde"},
                            {2, "Toallitas humedas", "Higiene", 36.50, 80, "Rojo"},
                            {3, "Formula infantil", "Alimento", 275.00, 22, "Blanco"},
                            {4, "Biberon anticolic", "Accesorios", 92.00, 35, "Rojo"},
                            {5, "Shampoo suave", "Higiene", 64.90, 28, "Verde"},
                            {6, "Papilla surtida", "Alimento", 24.50, 70, "Blanco"}
                    });
        }
        if (tablaVacia(conexion, "clientes")) {
            insertar(conexion, "INSERT INTO clientes(nombre, telefono, direccion, rfc, ultima_compra) VALUES (?, ?, ?, ?, ?)",
                    new Object[][]{
                            {"Mariana Lopez", "555-218-4490", "Av. Central 120", "LOMM920314AB1", "Panales y toallitas"},
                            {"Carlos Ruiz", "555-714-9201", "Calle Norte 45", "RUCC870921CD2", "Formula infantil"},
                            {"Paola Hernandez", "555-102-8337", "Privada Sol 18", "HEPP950206EF3", "Biberon anticolic"}
                    });
        }
        if (tablaVacia(conexion, "proveedores")) {
            insertar(conexion, "INSERT INTO proveedores(nombre, direccion, rfc, producto_principal) VALUES (?, ?, ?, ?)",
                    new Object[][]{
                            {"Baby Max Distribuciones", "Bodega 8, Parque Industrial", "BMD140812K91", "Panales"},
                            {"Dulce Bebe Mayorista", "Av. Comercio 225", "DBM170603P22", "Formula infantil"},
                            {"Higiene Kids", "Calle Limpia 77", "HKI190401M45", "Toallitas y shampoo"}
                    });
        }
        if (tablaVacia(conexion, "empleados")) {
            insertar(conexion, "INSERT INTO empleados(nombre, funcion, acceso, turno) VALUES (?, ?, ?, ?)",
                    new Object[][]{
                            {"Ana Torres", "Cajera", "Ventas e inventario", "Matutino"},
                            {"Luis Mendoza", "Encargado", "Administrador", "Vespertino"},
                            {"Sofia Garcia", "Almacen", "Inventario", "Mixto"}
                    });
        }
        if (tablaVacia(conexion, "ventas")) {
            insertar(conexion, "INSERT INTO ventas(folio, cliente, subtotal, descuento, total, estado) VALUES (?, ?, ?, ?, ?, ?)",
                    new Object[][]{
                            {"BB-1024", "Mostrador", 428.30, 0.00, 428.30, "Pagada"},
                            {"BB-1025", "Mariana Lopez", 226.40, 0.00, 226.40, "Pagada"},
                            {"BB-1026", "Carlos Ruiz", 275.00, 0.00, 275.00, "Preparando"}
                    });
        }
    }

    private static boolean tablaVacia(Connection conexion, String tabla) throws SQLException {
        try (Statement statement = conexion.createStatement();
             ResultSet resultado = statement.executeQuery("SELECT COUNT(*) FROM " + tabla)) {
            return resultado.next() && resultado.getInt(1) == 0;
        }
    }

    private static void insertar(Connection conexion, String sql, Object[][] filas) throws SQLException {
        try (PreparedStatement statement = conexion.prepareStatement(sql)) {
            for (Object[] fila : filas) {
                for (int i = 0; i < fila.length; i++) {
                    statement.setObject(i + 1, fila[i]);
                }
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }
}
