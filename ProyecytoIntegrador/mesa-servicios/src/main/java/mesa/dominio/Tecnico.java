package mesa.dominio;

import java.util.ArrayList;
import java.util.List;

/**
 * Clase abstracta: concentra el estado común (identidad, capacidad, solicitudes asignadas)
 * y deja a cada nivel decidir qué solicitudes puede atender.
 * Invariante: asignadas.size() nunca supera la capacidad.
 */
public abstract class Tecnico {
    private final String id;
    private final String nombre;
    private final int capacidad;
    private final List<Solicitud> asignadas = new ArrayList<>();

    protected Tecnico(String id, String nombre, int capacidad) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("El id del técnico no puede estar vacío");
        }
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del técnico no puede estar vacío");
        }
        if (capacidad < 1 || capacidad > 10) {
            throw new IllegalArgumentException("La capacidad debe estar entre 1 y 10");
        }
        this.id = id;
        this.nombre = nombre;
        this.capacidad = capacidad;
    }

    /** Variación por nivel: cada subclase define qué solicitudes atiende. */
    public abstract boolean puedeAtender(Solicitud solicitud);

    public abstract int getNivel();

    public boolean tieneCapacidad() {
        return asignadas.size() < capacidad;
    }

    /**
     * Asigna la solicitud al técnico. Comprueba todo antes de modificar nada.
     *
     * @throws IllegalArgumentException si la solicitud es nula o el técnico no puede atenderla
     * @throws IllegalStateException si no hay capacidad o la solicitud no está asignable
     */
    public void asignar(Solicitud solicitud) {
        if (solicitud == null) {
            throw new IllegalArgumentException("La solicitud no puede ser nula");
        }
        if (!puedeAtender(solicitud)) {
            throw new IllegalArgumentException("El técnico " + nombre + " (nivel " + getNivel()
                    + ") no puede atender la solicitud " + solicitud.getCodigo());
        }
        if (!tieneCapacidad()) {
            throw new IllegalStateException(
                    "El técnico " + nombre + " alcanzó su capacidad de " + capacidad);
        }
        solicitud.vincular(this);
        asignadas.add(solicitud);
        assert asignadas.size() <= capacidad : "La carga no puede superar la capacidad";
    }

    /**
     * Libera una solicitud asignada a este técnico.
     *
     * @throws IllegalArgumentException si la solicitud no está asignada a este técnico
     */
    public void liberar(Solicitud solicitud) {
        if (!asignadas.remove(solicitud)) {
            throw new IllegalArgumentException("La solicitud no está asignada al técnico " + nombre);
        }
        solicitud.desvincular();
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public int getCargaActual() {
        return asignadas.size();
    }

    /** Devuelve una copia: la lista interna nunca se expone. */
    public List<Solicitud> getAsignadas() {
        return new ArrayList<>(asignadas);
    }
}
