package excepcion;

/** Indica que la configuración requerida para iniciar el sistema no es válida. */
public class ConfiguracionException extends IllegalStateException {
    public ConfiguracionException(String mensaje) {
        super(mensaje);
    }
}
