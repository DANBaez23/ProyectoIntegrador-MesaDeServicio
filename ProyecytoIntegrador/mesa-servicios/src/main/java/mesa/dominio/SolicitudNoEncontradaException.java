package mesa.dominio;

/** Excepción de dominio (no verificada): se pidió una solicitud que no existe. */
public final class SolicitudNoEncontradaException extends RuntimeException {
    private final String codigo;

    public SolicitudNoEncontradaException(String codigo) {
        super("No existe la solicitud " + codigo);
        this.codigo = codigo;
    }

    public String getCodigo() {
        return codigo;
    }
}
