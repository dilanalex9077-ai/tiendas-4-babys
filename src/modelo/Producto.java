package modelo;

public class Producto {
    private final int id;
    private final String nombre;
    private final String categoria;
    private final double precio;
    private int stock;
    private final String color;

    public Producto(int id, String nombre, String categoria, double precio, int stock, String color) {
        this.id = id;
        this.nombre = nombre;
        this.categoria = categoria;
        this.precio = precio;
        this.stock = stock;
        this.color = color;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCategoria() {
        return categoria;
    }

    public double getPrecio() {
        return precio;
    }

    public int getStock() {
        return stock;
    }

    public String getColor() {
        return color;
    }

    public void descontarStock(int cantidad) {
        if (cantidad > stock) {
            throw new IllegalArgumentException("No hay suficiente stock");
        }
        stock -= cantidad;
    }
}
