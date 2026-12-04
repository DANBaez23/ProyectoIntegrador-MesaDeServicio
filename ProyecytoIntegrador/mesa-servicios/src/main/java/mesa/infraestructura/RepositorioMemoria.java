package mesa.infraestructura;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import mesa.aplicacion.RepositorioSolicitudes;
import mesa.dominio.Solicitud;

/** Implementación 1 del repositorio: guarda en un mapa en memoria. */
public class RepositorioMemoria implements RepositorioSolicitudes {
    private final Map<String, Solicitud> solicitudes = new HashMap<>();

    @Override
    public void guardar(Solicitud solicitud) {
        if (solicitud == null) {
            throw new IllegalArgumentException("La solicitud no puede ser nula");
        }
        solicitudes.put(solicitud.getCodigo(), solicitud);
    }

    @Override
    public Optional<Solicitud> buscarPorCodigo(String codigo) {
        return Optional.ofNullable(solicitudes.get(codigo));
    }
}
