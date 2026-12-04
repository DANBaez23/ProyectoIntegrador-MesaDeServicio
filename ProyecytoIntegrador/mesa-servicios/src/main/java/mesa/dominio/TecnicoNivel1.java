package mesa.dominio;

/** Técnico de primer nivel: atiende solo prioridades BAJA y MEDIA que no hayan sido escaladas. */
public class TecnicoNivel1 extends Tecnico {

    public TecnicoNivel1(String id, String nombre, int capacidad) {
        super(id, nombre, capacidad);
    }

    @Override
    public boolean puedeAtender(Solicitud solicitud) {
        boolean prioridadBasica = solicitud.getPrioridad() == Prioridad.BAJA
                || solicitud.getPrioridad() == Prioridad.MEDIA;
        return !solicitud.isEscalada() && prioridadBasica;
    }

    @Override
    public int getNivel() {
        return 1;
    }
}
