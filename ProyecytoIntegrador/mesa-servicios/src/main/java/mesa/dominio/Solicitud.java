package mesa.dominio;

import java.util.ArrayList;
import java.util.List;

/**
 * Solicitud de servicio. Protege sus invariantes:
 * - siempre tiene código, cliente, título y prioridad válidos;
 * - si el estado es ASIGNADA, tiene técnico; en cualquier otro estado, no;
 * - una solicitud se escala una sola vez y una solicitud CERRADA no cambia más.
 */
public class Solicitud {
    private final String codigo;
    private final Cliente cliente;
    private final String titulo;
    private final Prioridad prioridad;
    private final List<String> historial = new ArrayList<>();
    private EstadoSolicitud estado;
    private Tecnico tecnico;
    private boolean escalada;

    public Solicitud(String codigo, Cliente cliente, String titulo, Prioridad prioridad) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código de la solicitud no puede estar vacío");
        }
        if (cliente == null) {
            throw new IllegalArgumentException("La solicitud necesita un cliente");
        }
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("El título de la solicitud no puede estar vacío");
        }
        if (prioridad == null) {
            throw new IllegalArgumentException("La solicitud necesita una prioridad");
        }
        this.codigo = codigo;
        this.cliente = cliente;
        this.titulo = titulo;
        this.prioridad = prioridad;
        this.estado = EstadoSolicitud.ABIERTA;
        this.historial.add("Creada con prioridad " + prioridad);
    }

    // Visibilidad de paquete: solo Tecnico (mismo paquete) vincula y desvincula,
    // así la carga del técnico y el técnico de la solicitud no se desincronizan.
    void vincular(Tecnico nuevoTecnico) {
        if (estado != EstadoSolicitud.ABIERTA && estado != EstadoSolicitud.ESCALADA) {
            throw new IllegalStateException(
                    "La solicitud " + codigo + " no puede asignarse en estado " + estado);
        }
        this.tecnico = nuevoTecnico;
        this.estado = EstadoSolicitud.ASIGNADA;
        historial.add("Asignada a " + nuevoTecnico.getNombre());
    }

    void desvincular() {
        this.tecnico = null;
        this.estado = escalada ? EstadoSolicitud.ESCALADA : EstadoSolicitud.ABIERTA;
        historial.add("Técnico liberado");
    }

    /** Escala la solicitud al nivel 2. Solo se permite una vez y si está ASIGNADA. */
    public void escalar() {
        if (estado != EstadoSolicitud.ASIGNADA) {
            throw new EscalamientoNoPermitidoException(codigo,
                    "solo se escalan solicitudes asignadas (estado actual: " + estado + ")");
        }
        if (escalada) {
            throw new EscalamientoNoPermitidoException(codigo, "ya fue escalada una vez");
        }
        tecnico.liberar(this);
        escalada = true;
        estado = EstadoSolicitud.ESCALADA;
        historial.add("Escalada al nivel 2");
    }

    /** Cierra la solicitud y libera al técnico. Solo se cierra una solicitud ASIGNADA. */
    public void cerrar() {
        if (estado != EstadoSolicitud.ASIGNADA) {
            throw new IllegalStateException(
                    "Solo se puede cerrar una solicitud asignada; estado actual: " + estado);
        }
        tecnico.liberar(this);
        estado = EstadoSolicitud.CERRADA;
        historial.add("Cerrada");
    }

    /** Indica si ya se superó el tiempo objetivo de la prioridad. */
    public boolean estaVencida(int horasTranscurridas) {
        if (horasTranscurridas < 0) {
            throw new IllegalArgumentException("Las horas transcurridas no pueden ser negativas");
        }
        return horasTranscurridas > prioridad.getHorasObjetivo();
    }

    public String getCodigo() {
        return codigo;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public String getTitulo() {
        return titulo;
    }

    public Prioridad getPrioridad() {
        return prioridad;
    }

    public EstadoSolicitud getEstado() {
        return estado;
    }

    public Tecnico getTecnico() {
        return tecnico;
    }

    public boolean isEscalada() {
        return escalada;
    }

    /** Devuelve una copia: la lista interna nunca se expone. */
    public List<String> getHistorial() {
        return new ArrayList<>(historial);
    }
}
