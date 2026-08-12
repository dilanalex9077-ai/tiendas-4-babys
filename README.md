# Tiendas 4 Babys

Aplicación de escritorio Java Swing con persistencia MySQL para administrar ventas,
inventario, clientes, proveedores y empleados.

## Requisitos y ejecución

- JDK 17 o superior.
- MySQL Server disponible en `localhost:3306`.
- Driver JDBC incluido en `lib/`.

Configure las credenciales sin modificar el código:

```powershell
$env:TIENDAS_DB_USUARIO='root'
$env:TIENDAS_DB_PASSWORD='su_password'
```

Después ejecute `Main` desde IntelliJ IDEA. La aplicación crea la base y carga datos
iniciales automáticamente. También puede importar `MRD_3IRD-G1.sql` en MySQL.

## Arquitectura

- `modelo`: entidades del dominio encapsuladas.
- `dao`: CRUD con `PreparedStatement` y transacción de venta.
- `conexion`: conexión reutilizable e inicialización de esquema.
- `excepcion`: errores personalizados con conservación de la causa.
- `vista`: interfaz y validaciones Swing.

## Compilación manual

```powershell
javac -encoding UTF-8 -cp "lib/mysql-connector-j-9.6.0.jar" -d out (Get-ChildItem src -Recurse -Filter *.java).FullName
java -cp "out;lib/mysql-connector-j-9.6.0.jar" Main
```
