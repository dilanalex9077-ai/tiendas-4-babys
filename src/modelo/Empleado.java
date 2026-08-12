package modelo;

public class Empleado {
    private final String nombre;
    private final String funcion;
    private final String acceso;
    private final String turno;

    public Empleado(String nombre, String funcion, String acceso, String turno) {
        this.nombre = nombre;
        this.funcion = funcion;
        this.acceso = acceso;
        this.turno = turno;
    }

    public String getNombre() {
        return nombre;
    }

    public String getFuncion() {
        return funcion;
    }

    public String getAcceso() {
        return acceso;
    }

    public String getTurno() {
        return turno;
    }
}
