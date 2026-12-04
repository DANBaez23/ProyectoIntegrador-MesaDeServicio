package mesa.dominio;

/**
 * Prioridad de una solicitud y tiempo objetivo de atención en horas.
 * Clase con constructor privado: las únicas prioridades posibles son las constantes de abajo.
 */
public final class Prioridad {
    public static final Prioridad BAJA = new Prioridad("BAJA", 72);
    public static final Prioridad MEDIA = new Prioridad("MEDIA", 24);
    public static final Prioridad ALTA = new Prioridad("ALTA", 8);
    public static final Prioridad CRITICA = new Prioridad("CRITICA", 4);

    private final String nombre;
    private final int horasObjetivo;

    private Prioridad(String nombre, int horasObjetivo) {
        this.nombre = nombre;
        this.horasObjetivo = horasObjetivo;
    }

    public int getHorasObjetivo() {
        return horasObjetivo;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
