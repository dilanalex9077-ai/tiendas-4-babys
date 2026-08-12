package dao;

import conexion.ConexionBD;
import modelo.Proveedor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProveedorDAO {
    public List<Proveedor> obtenerTodos() {
        List<Proveedor> proveedores = new ArrayList<>();
        String sql = "SELECT nombre, direccion, rfc, producto_principal FROM proveedores ORDER BY nombre";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql);
             ResultSet resultado = statement.executeQuery()) {
            while (resultado.next()) {
                proveedores.add(new Proveedor(
                        resultado.getString("nombre"),
                        resultado.getString("direccion"),
                        resultado.getString("rfc"),
                        resultado.getString("producto_principal")
                ));
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("No se pudieron consultar los proveedores", exception);
        }
        return proveedores;
    }

    public List<Proveedor> buscar(String texto) {
        String filtro = texto == null ? "" : texto.trim();
        if (filtro.isEmpty() || filtro.equals("Buscar proveedor por nombre, RFC o producto")) {
            return obtenerTodos();
        }

        List<Proveedor> proveedores = new ArrayList<>();
        String sql = """
                SELECT nombre, direccion, rfc, producto_principal
                FROM proveedores
                WHERE nombre LIKE ? OR rfc LIKE ? OR producto_principal LIKE ?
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
                    proveedores.add(new Proveedor(
                            resultado.getString("nombre"),
                            resultado.getString("direccion"),
                            resultado.getString("rfc"),
                            resultado.getString("producto_principal")
                    ));
                }
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("No se pudieron buscar proveedores", exception);
        }
        return proveedores;
    }

    public void agregar(Proveedor proveedor) {
        String sql = "INSERT INTO proveedores(nombre, direccion, rfc, producto_principal) VALUES (?, ?, ?, ?)";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {
            statement.setString(1, proveedor.getNombre());
            statement.setString(2, proveedor.getDireccion());
            statement.setString(3, proveedor.getRfc());
            statement.setString(4, proveedor.getProductoPrincipal());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("No se pudo agregar el proveedor", exception);
        }
    }

    public void editar(String rfcOriginal, Proveedor proveedor) {
        String sql = "UPDATE proveedores SET nombre = ?, direccion = ?, rfc = ?, producto_principal = ? WHERE rfc = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {
            statement.setString(1, proveedor.getNombre());
            statement.setString(2, proveedor.getDireccion());
            statement.setString(3, proveedor.getRfc());
            statement.setString(4, proveedor.getProductoPrincipal());
            statement.setString(5, rfcOriginal);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("No se pudo editar el proveedor", exception);
        }
    }

    public void borrar(String rfc) {
        String sql = "DELETE FROM proveedores WHERE rfc = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {
            statement.setString(1, rfc);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("No se pudo borrar el proveedor", exception);
        }
    }
}
