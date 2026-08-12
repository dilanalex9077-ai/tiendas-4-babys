package modelo;

public class Venta {
    private final String folio;
    private final String cliente;
    private final double subtotal;
    private final double descuento;
    private final double total;
    private final String estado;

    public Venta(String folio, String cliente, double total, String estado) {
        this(folio, cliente, total, 0, total, estado);
    }

    public Venta(String folio, String cliente, double subtotal, double descuento, double total, String estado) {
        this.folio = folio;
        this.cliente = cliente;
        this.subtotal = subtotal;
        this.descuento = descuento;
        this.total = total;
        this.estado = estado;
    }

    public String getFolio() {
        return folio;
    }

    public String getCliente() {
        return cliente;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getDescuento() {
        return descuento;
    }

    public double getTotal() {
        return total;
    }

    public String getEstado() {
        return estado;
    }
}
