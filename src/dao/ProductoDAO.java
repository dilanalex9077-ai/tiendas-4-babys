package dao;

import conexion.ConexionBD;
import modelo.Producto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAO {
    public List<Producto> obtenerTodos() {
        List<Producto> productos = new ArrayList<>();
        String sql = "SELECT id, nombre, categoria, precio, stock, color FROM productos ORDER BY id";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql);
             ResultSet resultado = statement.executeQuery()) {
            while (resultado.next()) {
                productos.add(mapearProducto(resultado));
            }
        } catch (SQLException exception) {
            mostrarError("No se pudieron consultar los productos", exception);
        }
        return productos;
    }

    public List<Producto> buscar(String texto) {
        String filtro = texto == null ? "" : texto.trim();
        if (filtro.isEmpty() || filtro.equals("Buscar por producto o categoria")) {
            return obtenerTodos();
        }

        List<Producto> productos = new ArrayList<>();
        String sql = """
                SELECT id, nombre, categoria, precio, stock, color
                FROM productos
                WHERE nombre LIKE ? OR categoria LIKE ?
                ORDER BY id
                """;

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {
            statement.setString(1, "%" + filtro + "%");
            statement.setString(2, "%" + filtro + "%");
            try (ResultSet resultado = statement.executeQuery()) {
                while (resultado.next()) {
                    productos.add(mapearProducto(resultado));
                }
            }
        } catch (SQLException exception) {
            mostrarError("No se pudieron buscar productos", exception);
        }
        return productos;
    }

    public void actualizarStock(int id, int nuevoStock) {
        String sql = "UPDATE productos SET stock = ? WHERE id = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {
            statement.setInt(1, nuevoStock);
            statement.setInt(2, id);
            statement.executeUpdate();
        } catch (SQLException exception) {
            mostrarError("No se pudo actualizar el stock", exception);
        }
    }

    public void agregar(Producto producto) {
        String sql = "INSERT INTO productos(id, nombre, categoria, precio, stock, color) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {
            statement.setInt(1, siguienteId(conexion));
            statement.setString(2, producto.getNombre());
            statement.setString(3, producto.getCategoria());
            statement.setDouble(4, producto.getPrecio());
            statement.setInt(5, producto.getStock());
            statement.setString(6, producto.getColor());
            statement.executeUpdate();
        } catch (SQLException exception) {
            mostrarError("No se pudo agregar el producto", exception);
        }
    }

    public void editar(Producto producto) {
        String sql = "UPDATE productos SET nombre = ?, categoria = ?, precio = ?, stock = ?, color = ? WHERE id = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {
            statement.setString(1, producto.getNombre());
            statement.setString(2, producto.getCategoria());
            statement.setDouble(3, producto.getPrecio());
            statement.setInt(4, producto.getStock());
            statement.setString(5, producto.getColor());
            statement.setInt(6, producto.getId());
            statement.executeUpdate();
        } catch (SQLException exception) {
            mostrarError("No se pudo editar el producto", exception);
        }
    }

    public void borrar(int id) {
        String sql = "DELETE FROM productos WHERE id = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException exception) {
            mostrarError("No se pudo borrar el producto", exception);
        }
    }

    private int siguienteId(Connection conexion) throws SQLException {
        try (PreparedStatement statement = conexion.prepareStatement("SELECT COALESCE(MAX(id), 0) + 1 FROM productos");
             ResultSet resultado = statement.executeQuery()) {
            resultado.next();
            return resultado.getInt(1);
        }
    }

    private Producto mapearProducto(ResultSet resultado) throws SQLException {
        return new Producto(
                resultado.getInt("id"),
                resultado.getString("nombre"),
                resultado.getString("categoria"),
                resultado.getDouble("precio"),
                resultado.getInt("stock"),
                resultado.getString("color")
        );
    }

    private void mostrarError(String mensaje, SQLException exception) {
        throw new IllegalStateException(mensaje, exception);
    }
}
