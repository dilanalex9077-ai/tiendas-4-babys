package dao;

import conexion.ConexionBD;
import modelo.Empleado;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EmpleadoDAO {
    public List<Empleado> obtenerTodos() {
        List<Empleado> empleados = new ArrayList<>();
        String sql = "SELECT nombre, funcion, acceso, turno FROM empleados ORDER BY nombre";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql);
             ResultSet resultado = statement.executeQuery()) {
            while (resultado.next()) {
                empleados.add(new Empleado(
                        resultado.getString("nombre"),
                        resultado.getString("funcion"),
                        resultado.getString("acceso"),
                        resultado.getString("turno")
                ));
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("No se pudieron consultar los empleados", exception);
        }
        return empleados;
    }

    public List<Empleado> buscar(String texto) {
        String filtro = texto == null ? "" : texto.trim();
        if (filtro.isEmpty() || filtro.equals("Buscar empleado por nombre, funcion o acceso")) {
            return obtenerTodos();
        }

        List<Empleado> empleados = new ArrayList<>();
        String sql = """
                SELECT nombre, funcion, acceso, turno
                FROM empleados
                WHERE nombre LIKE ? OR funcion LIKE ? OR acceso LIKE ?
                ORDER BY nombre
                """;
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {
            String like = "%" + filtro + "%";
            statement.setString(1, like);
            statement.setString(2, like);
            statement.setString(3, like);
            try (ResultSet resultado = statement.executeQuery()) {
                while (resultado.next()) {
                    empleados.add(new Empleado(
                            resultado.getString("nombre"),
                            resultado.getString("funcion"),
                            resultado.getString("acceso"),
                            resultado.getString("turno")
                    ));
                }
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("No se pudieron buscar empleados", exception);
        }
        return empleados;
    }

    public void agregar(Empleado empleado) {
        String sql = "INSERT INTO empleados(nombre, funcion, acceso, turno) VALUES (?, ?, ?, ?)";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {
            statement.setString(1, empleado.getNombre());
            statement.setString(2, empleado.getFuncion());
            statement.setString(3, empleado.getAcceso());
            statement.setString(4, empleado.getTurno());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("No se pudo agregar el empleado", exception);
        }
    }

    public void editar(String nombreOriginal, Empleado empleado) {
        String sql = "UPDATE empleados SET nombre = ?, funcion = ?, acceso = ?, turno = ? WHERE nombre = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {
            statement.setString(1, empleado.getNombre());
            statement.setString(2, empleado.getFuncion());
            statement.setString(3, empleado.getAcceso());
            statement.setString(4, empleado.getTurno());
            statement.setString(5, nombreOriginal);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("No se pudo editar el empleado", exception);
        }
    }

    public void borrar(String nombre) {
        String sql = "DELETE FROM empleados WHERE nombre = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {
            statement.setString(1, nombre);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("No se pudo borrar el empleado", exception);
        }
    }
}
