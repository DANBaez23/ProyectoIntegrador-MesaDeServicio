package mesa.aplicacion;

/**
 * Fallo de infraestructura traducido: oculta IOException al resto de capas
 * pero conserva la causa original para el diagnóstico (getCause()).
 */
public final class PersistenciaException extends RuntimeException {

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
