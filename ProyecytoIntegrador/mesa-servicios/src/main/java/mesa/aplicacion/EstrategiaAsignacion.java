package mesa.aplicacion;

import java.util.List;
import java.util.Optional;
import mesa.dominio.Solicitud;
import mesa.dominio.Tecnico;

/** Interfaz 2: política para elegir técnico. Devuelve vacío si nadie puede atender. */
public interface EstrategiaAsignacion {
    Optional<Tecnico> elegir(List<Tecnico> tecnicos, Solicitud solicitud);
}
