package dao;

import conexion.ConexionBD;
import modelo.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {
    public List<Cliente> obtenerClientesFrecuentes() {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT nombre, telefono, direccion, rfc, ultima_compra FROM clientes ORDER BY nombre";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql);
             ResultSet resultado = statement.executeQuery()) {
            while (resultado.next()) {
                clientes.add(new Cliente(
                        resultado.getString("nombre"),
                        resultado.getString("telefono"),
                        resultado.getString("direccion"),
                        resultado.getString("rfc"),
                        resultado.getString("ultima_compra")
                ));
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("No se pudieron consultar los clientes", exception);
        }
        return clientes;
    }

    public List<Cliente> buscar(String texto) {
        String filtro = texto == null ? "" : texto.trim();
        if (filtro.isEmpty() || filtro.equals("Buscar cliente por nombre, telefono o RFC")) {
            return obtenerClientesFrecuentes();
        }

        List<Cliente> clientes = new ArrayList<>();
        String sql = """
                SELECT nombre, telefono, direccion, rfc, ultima_compra
                FROM clientes
                WHERE nombre LIKE ? OR telefono LIKE ? OR rfc LIKE ?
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
                    clientes.add(new Cliente(
                            resultado.getString("nombre"),
                            resultado.getString("telefono"),
                            resultado.getString("direccion"),
                            resultado.getString("rfc"),
                            resultado.getString("ultima_compra")
                    ));
                }
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("No se pudieron buscar clientes", exception);
        }
        return clientes;
    }

    public void agregar(Cliente cliente) {
        String sql = "INSERT INTO clientes(nombre, telefono, direccion, rfc, ultima_compra) VALUES (?, ?, ?, ?, ?)";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {
            statement.setString(1, cliente.getNombre());
            statement.setString(2, cliente.getTelefono());
            statement.setString(3, cliente.getDireccion());
            statement.setString(4, cliente.getRfc());
            statement.setString(5, cliente.getUltimaCompra());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("No se pudo agregar el cliente", exception);
        }
    }

    public void editar(String rfcOriginal, Cliente cliente) {
        String sql = "UPDATE clientes SET nombre = ?, telefono = ?, direccion = ?, rfc = ?, ultima_compra = ? WHERE rfc = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {
            statement.setString(1, cliente.getNombre());
            statement.setString(2, cliente.getTelefono());
            statement.setString(3, cliente.getDireccion());
            statement.setString(4, cliente.getRfc());
            statement.setString(5, cliente.getUltimaCompra());
            statement.setString(6, rfcOriginal);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("No se pudo editar el cliente", exception);
        }
    }

    public void borrar(String rfc) {
        String sql = "DELETE FROM clientes WHERE rfc = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql)) {
            statement.setString(1, rfc);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("No se pudo borrar el cliente", exception);
        }
    }
}
