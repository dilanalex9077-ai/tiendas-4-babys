package modelo;

public class Cliente {
    private final String nombre;
    private final String telefono;
    private final String direccion;
    private final String rfc;
    private final String ultimaCompra;

    public Cliente(String nombre, String telefono, String direccion, String rfc, String ultimaCompra) {
        this.nombre = nombre;
        this.telefono = telefono;
        this.direccion = direccion;
        this.rfc = rfc;
        this.ultimaCompra = ultimaCompra;
    }

    public String getNombre() {
        return nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getRfc() {
        return rfc;
    }

    public String getUltimaCompra() {
        return ultimaCompra;
    }
}
