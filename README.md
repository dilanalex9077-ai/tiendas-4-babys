# Tiendas 4 Babys

Aplicación de escritorio Java Swing con persistencia MySQL para administrar ventas,
inventario, clientes, proveedores y empleados.

## Requisitos

- JDK 17 o superior.
- MySQL Community Server 8.x, iniciado y disponible en `localhost:3306`.
- El cliente de MySQL (`mysql`) en el `PATH` si se desea importar el script de forma manual.
- El driver JDBC ya está incluido en `lib/mysql-connector-j-9.6.0.jar`.

Compruebe las herramientas instaladas desde PowerShell:

```powershell
java -version
javac -version
mysql --version
```

## Instalar y configurar MySQL

1. Descargue e instale **MySQL Community Server** desde el instalador oficial de MySQL para Windows.
2. Durante la instalación, cree o conserve un usuario de MySQL con permisos para crear la base de datos `tiendas_4_babys`.
3. Inicie el servicio de MySQL y confirme que escucha en el puerto `3306`.
4. Antes de compilar o ejecutar, defina las credenciales solamente para la sesión actual de PowerShell:

```powershell
$env:TIENDAS_DB_USUARIO = 'root'
$env:TIENDAS_DB_PASSWORD = 'coloque_aqui_su_contrasena'
```

No agregue la contraseña a `README.md`, al código fuente, a scripts ni al control de versiones. Al cerrar la ventana de PowerShell, estas variables dejan de estar definidas.

> La aplicación usa `root` y una contraseña vacía solo como valores predeterminados. Configure ambas variables en entornos reales.

## Base de datos

Al iniciar, la aplicación crea la base, las tablas y los datos iniciales si todavía no existen. Como alternativa, puede cargar el script incluido (`database_tiendas_4_babys.sql`) antes de ejecutar la aplicación:

```powershell
Get-Content -Raw .\database_tiendas_4_babys.sql | mysql -h localhost -u $env:TIENDAS_DB_USUARIO -p
```

El comando solicita la contraseña de forma interactiva; no la escribe en el historial de comandos. Los comentarios del script describen las tablas y las dos relaciones de `venta_detalles` con `ventas` y `productos`.

## Compilar y ejecutar

Desde la raíz del repositorio, ejecute:

```powershell
javac -encoding UTF-8 -cp "lib/mysql-connector-j-9.6.0.jar" -d out (Get-ChildItem .\src -Recurse -Filter *.java).FullName
java -cp "out;lib/mysql-connector-j-9.6.0.jar" Main
```

También puede abrir el proyecto en IntelliJ IDEA, marcar `src` como directorio de código fuente y ejecutar `src/Main.java`. El archivo principal inicializa MySQL antes de mostrar la ventana.

## Módulos

- `modelo`: define las entidades del dominio (`Producto`, `Cliente`, `Venta` y sus datos asociados) usadas por la interfaz y la persistencia.
- `dao`: implementa las operaciones CRUD con JDBC y `PreparedStatement`; `VentaDAO` administra la venta y sus detalles como una transacción.
- `conexion`: centraliza la lectura de la configuración de MySQL, la apertura de conexiones y la creación inicial del esquema y datos de prueba.
- `excepcion`: agrupa excepciones propias de configuración y persistencia, conservando la causa original para facilitar el diagnóstico.
- `vista`: contiene la interfaz Swing (`VentanaPrincipal`), las validaciones de captura y las acciones disponibles al usuario.
