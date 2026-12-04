package mesa.dominio;

/** Técnico de segundo nivel: atiende cualquier solicitud, incluidas las escaladas. */
public class TecnicoNivel2 extends Tecnico {

    public TecnicoNivel2(String id, String nombre, int capacidad) {
        super(id, nombre, capacidad);
    }

    @Override
    public boolean puedeAtender(Solicitud solicitud) {
        return true;
    }

    @Override
    public int getNivel() {
        return 2;
    }
}
