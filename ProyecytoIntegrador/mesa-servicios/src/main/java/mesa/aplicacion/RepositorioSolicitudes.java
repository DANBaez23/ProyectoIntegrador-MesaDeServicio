package mesa.aplicacion;

import java.util.Optional;
import mesa.dominio.Solicitud;

/** Interfaz 1: contrato de almacenamiento. Las implementaciones son sustituibles. */
public interface RepositorioSolicitudes {

    /**
     * Guarda la solicitud.
     *
     * @throws PersistenciaException si el almacenamiento falla (la causa queda encadenada)
     */
    void guardar(Solicitud solicitud);

    /** La ausencia es un resultado normal en una consulta, por eso se usa Optional. */
    Optional<Solicitud> buscarPorCodigo(String codigo);
}
