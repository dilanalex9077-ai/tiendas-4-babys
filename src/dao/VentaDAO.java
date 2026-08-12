package dao;

import excepcion.PersistenciaException;

import conexion.ConexionBD;
import modelo.Venta;
import modelo.VentaDetalle;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class VentaDAO {
    public List<Venta> obtenerRecientes() {
        List<Venta> ventas = new ArrayList<>();
        String sql = "SELECT folio, cliente, subtotal, descuento, total, estado FROM ventas ORDER BY id DESC LIMIT 20";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement = conexion.prepareStatement(sql);
             ResultSet resultado = statement.executeQuery()) {
            while (resultado.next()) {
                ventas.add(new Venta(
                        resultado.getString("folio"),
                        resultado.getString("cliente"),
                        resultado.getDouble("subtotal"),
                        resultado.getDouble("descuento"),
                        resultado.getDouble("total"),
                        resultado.getString("estado")
                ));
            }
        } catch (SQLException exception) {
            throw new PersistenciaException("No se pudieron consultar las ventas", exception);
        }
        return ventas;
    }

    public void registrar(Venta venta) {
        registrar(venta, List.of());
    }

    public void registrar(Venta venta, List<VentaDetalle> detalles) {
        String sqlVenta = "INSERT INTO ventas(folio, cliente, subtotal, descuento, total, estado) VALUES (?, ?, ?, ?, ?, ?)";
        String sqlDetalle = """
                INSERT INTO venta_detalles(venta_id, producto_id, producto_nombre, cantidad, precio_unitario, importe)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        String sqlStock = """
                UPDATE productos
                SET stock = stock - ?
                WHERE id = ? AND stock >= ?
                """;

        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement ventaStatement = conexion.prepareStatement(sqlVenta, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement detalleStatement = conexion.prepareStatement(sqlDetalle);
                 PreparedStatement stockStatement = conexion.prepareStatement(sqlStock)) {
                ventaStatement.setString(1, venta.getFolio());
                ventaStatement.setString(2, venta.getCliente());
                ventaStatement.setDouble(3, venta.getSubtotal());
                ventaStatement.setDouble(4, venta.getDescuento());
                ventaStatement.setDouble(5, venta.getTotal());
                ventaStatement.setString(6, venta.getEstado());
                ventaStatement.executeUpdate();

                int ventaId = obtenerVentaId(ventaStatement);
                for (VentaDetalle detalle : detalles) {
                    stockStatement.setInt(1, detalle.getCantidad());
                    stockStatement.setInt(2, detalle.getProductoId());
                    stockStatement.setInt(3, detalle.getCantidad());
                    if (stockStatement.executeUpdate() != 1) {
                        throw new SQLException("Stock insuficiente para " + detalle.getProductoNombre());
                    }

                    detalleStatement.setInt(1, ventaId);
                    detalleStatement.setInt(2, detalle.getProductoId());
                    detalleStatement.setString(3, detalle.getProductoNombre());
                    detalleStatement.setInt(4, detalle.getCantidad());
                    detalleStatement.setDouble(5, detalle.getPrecioUnitario());
                    detalleStatement.setDouble(6, detalle.getImporte());
                    detalleStatement.addBatch();
                }
                detalleStatement.executeBatch();
                conexion.commit();
            } catch (SQLException exception) {
                conexion.rollback();
                throw exception;
            } finally {
                conexion.setAutoCommit(true);
            }
        } catch (SQLException exception) {
            throw new PersistenciaException("No se pudo registrar la venta", exception);
        }
    }

    private int obtenerVentaId(PreparedStatement statement) throws SQLException {
        try (ResultSet claves = statement.getGeneratedKeys()) {
            if (claves.next()) {
                return claves.getInt(1);
            }
            throw new SQLException("No se genero el identificador de la venta");
        }
    }
}
