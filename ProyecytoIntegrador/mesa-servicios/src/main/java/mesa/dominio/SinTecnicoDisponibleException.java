package mesa.dominio;

/** Excepción de dominio (no verificada): ningún técnico puede atender la solicitud ahora. */
public final class SinTecnicoDisponibleException extends RuntimeException {
    private final String codigoSolicitud;

    public SinTecnicoDisponibleException(String codigoSolicitud) {
        super("No hay técnicos disponibles para la solicitud " + codigoSolicitud);
        this.codigoSolicitud = codigoSolicitud;
    }

    public String getCodigoSolicitud() {
        return codigoSolicitud;
    }
}
