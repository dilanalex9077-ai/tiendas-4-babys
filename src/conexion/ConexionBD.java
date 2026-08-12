package conexion;

import excepcion.ConfiguracionException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConexionBD {
    private static final String SERVIDOR = "jdbc:mysql://localhost:3306/";
    private static final String BASE_DATOS = "tiendas_4_babys";
    private static final String PARAMETROS = "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USUARIO = obtenerConfiguracion("tiendas.db.usuario", "TIENDAS_DB_USUARIO", "root");
    private static final String PASSWORD = obtenerConfiguracion("tiendas.db.password", "TIENDAS_DB_PASSWORD", "");

    private ConexionBD() {
    }

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(SERVIDOR + BASE_DATOS + PARAMETROS, USUARIO, PASSWORD);
    }

    public static Connection obtenerConexionServidor() throws SQLException {
        return DriverManager.getConnection(SERVIDOR + PARAMETROS, USUARIO, PASSWORD);
    }

    public static String obtenerEstado() {
        return "MySQL Workbench conectado";
    }

    private static String obtenerConfiguracion(String propiedad, String variableEntorno, String valorPredeterminado) {
        String valor = System.getProperty(propiedad);
        if (valor == null || valor.isBlank()) {
            valor = System.getenv(variableEntorno);
        }
        if (valor == null) {
            valor = valorPredeterminado;
        }
        if (valor.contains("\n") || valor.contains("\r")) {
            throw new ConfiguracionException("La configuración " + propiedad + " contiene caracteres no válidos");
        }
        return valor;
    }
}
