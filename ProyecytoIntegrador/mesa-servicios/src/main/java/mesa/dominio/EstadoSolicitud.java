package mesa.dominio;

/**
 * Estados posibles de una solicitud.
 * Clase con constructor privado: los únicos estados posibles son las constantes de abajo.
 */
public final class EstadoSolicitud {
    public static final EstadoSolicitud ABIERTA = new EstadoSolicitud("ABIERTA");
    public static final EstadoSolicitud ASIGNADA = new EstadoSolicitud("ASIGNADA");
    public static final EstadoSolicitud ESCALADA = new EstadoSolicitud("ESCALADA");
    public static final EstadoSolicitud CERRADA = new EstadoSolicitud("CERRADA");

    private final String nombre;

    private EstadoSolicitud(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
