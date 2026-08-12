package modelo;

public class Proveedor {
    private final String nombre;
    private final String direccion;
    private final String rfc;
    private final String productoPrincipal;

    public Proveedor(String nombre, String direccion, String rfc, String productoPrincipal) {
        this.nombre = nombre;
        this.direccion = direccion;
        this.rfc = rfc;
        this.productoPrincipal = productoPrincipal;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getRfc() {
        return rfc;
    }

    public String getProductoPrincipal() {
        return productoPrincipal;
    }
}
