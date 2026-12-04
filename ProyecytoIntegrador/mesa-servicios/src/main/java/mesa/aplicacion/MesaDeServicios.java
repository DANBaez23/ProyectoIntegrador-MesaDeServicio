package mesa.aplicacion;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import mesa.dominio.Cliente;
import mesa.dominio.Prioridad;
import mesa.dominio.SinTecnicoDisponibleException;
import mesa.dominio.Solicitud;
import mesa.dominio.SolicitudNoEncontradaException;
import mesa.dominio.Tecnico;

/**
 * Servicio de la mesa: coordina repositorio, estrategia y dominio.
 * Depende de las interfaces, no de implementaciones concretas.
 */
public class MesaDeServicios {
    private final RepositorioSolicitudes repositorio;
    private final EstrategiaAsignacion estrategia;
    private final List<Tecnico> tecnicos = new ArrayList<>();

    public MesaDeServicios(RepositorioSolicitudes repositorio, EstrategiaAsignacion estrategia) {
        if (repositorio == null || estrategia == null) {
            throw new IllegalArgumentException("El repositorio y la estrategia son obligatorios");
        }
        this.repositorio = repositorio;
        this.estrategia = estrategia;
    }

    public void registrarTecnico(Tecnico tecnico) {
        if (tecnico == null) {
            throw new IllegalArgumentException("El técnico no puede ser nulo");
        }
        tecnicos.add(tecnico);
    }

    /**
     * @throws IllegalArgumentException si los datos son inválidos o el código ya existe
     * @throws PersistenciaException si no se puede guardar
     */
    public Solicitud crearSolicitud(String codigo, Cliente cliente, String titulo, Prioridad prioridad) {
        Solicitud solicitud = new Solicitud(codigo, cliente, titulo, prioridad);
        if (repositorio.buscarPorCodigo(codigo).isPresent()) {
            throw new IllegalArgumentException("Ya existe una solicitud con el código " + codigo);
        }
        repositorio.guardar(solicitud);
        return solicitud;
    }

    /**
     * Asigna la solicitud a un técnico elegido por la estrategia.
     * Garantía fuerte: si guardar falla, se libera al técnico y la solicitud queda como estaba.
     *
     * @throws SolicitudNoEncontradaException si el código no existe
     * @throws SinTecnicoDisponibleException si nadie puede atenderla
     * @throws PersistenciaException si falla el almacenamiento
     */
    public Tecnico asignar(String codigo) {
        Solicitud solicitud = buscar(codigo);
        Optional<Tecnico> elegido = estrategia.elegir(new ArrayList<>(tecnicos), solicitud);
        if (elegido.isEmpty()) {
            throw new SinTecnicoDisponibleException(codigo);
        }
        Tecnico tecnico = elegido.get();
        tecnico.asignar(solicitud);
        try {
            repositorio.guardar(solicitud);
        } catch (PersistenciaException e) {
            tecnico.liberar(solicitud); // compensación: se deshace el cambio en memoria
            throw e;
        }
        return tecnico;
    }

    /**
     * Escala la solicitud. Garantía básica: ante un fallo de guardado los objetos
     * quedan en un estado válido, pero el almacenamiento puede quedar desactualizado.
     */
    public Solicitud escalar(String codigo) {
        Solicitud solicitud = buscar(codigo);
        solicitud.escalar();
        repositorio.guardar(solicitud);
        return solicitud;
    }

    public Solicitud cerrar(String codigo) {
        Solicitud solicitud = buscar(codigo);
        solicitud.cerrar();
        repositorio.guardar(solicitud);
        return solicitud;
    }

    /** @throws SolicitudNoEncontradaException si no existe */
    public Solicitud buscar(String codigo) {
        Optional<Solicitud> encontrada = repositorio.buscarPorCodigo(codigo);
        if (encontrada.isEmpty()) {
            throw new SolicitudNoEncontradaException(codigo);
        }
        return encontrada.get();
    }
}
