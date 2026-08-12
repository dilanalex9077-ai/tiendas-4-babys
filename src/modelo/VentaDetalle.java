package modelo;

public class VentaDetalle {
    private final int productoId;
    private final String productoNombre;
    private final int cantidad;
    private final double precioUnitario;

    public VentaDetalle(int productoId, String productoNombre, int cantidad, double precioUnitario) {
        this.productoId = productoId;
        this.productoNombre = productoNombre;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
    }

    public int getProductoId() {
        return productoId;
    }

    public String getProductoNombre() {
        return productoNombre;
    }

    public int getCantidad() {
        return cantidad;
    }

    public double getPrecioUnitario() {
        return precioUnitario;
    }

    public double getImporte() {
        return precioUnitario * cantidad;
    }
}
