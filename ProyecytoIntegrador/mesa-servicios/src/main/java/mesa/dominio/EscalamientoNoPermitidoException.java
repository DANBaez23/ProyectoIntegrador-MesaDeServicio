package mesa.dominio;

/** Excepción de dominio (no verificada): la solicitud no puede escalarse en su estado actual. */
public final class EscalamientoNoPermitidoException extends RuntimeException {
    private final String codigoSolicitud;

    public EscalamientoNoPermitidoException(String codigoSolicitud, String motivo) {
        super("La solicitud " + codigoSolicitud + " no puede escalarse: " + motivo);
        this.codigoSolicitud = codigoSolicitud;
    }

    public String getCodigoSolicitud() {
        return codigoSolicitud;
    }
}
