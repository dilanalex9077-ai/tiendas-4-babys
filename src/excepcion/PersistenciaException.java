package excepcion;

/**
 * Indica un fallo controlado al conectar o ejecutar una operación de datos.
 * Conserva la causa original para facilitar el diagnóstico técnico.
 */
public class PersistenciaException extends IllegalStateException {
    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
