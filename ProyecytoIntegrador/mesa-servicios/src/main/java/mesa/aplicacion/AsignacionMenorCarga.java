package mesa.aplicacion;

import java.util.List;
import java.util.Optional;
import mesa.dominio.Solicitud;
import mesa.dominio.Tecnico;

/** Entre los técnicos elegibles, elige el que tiene menos solicitudes asignadas. */
public class AsignacionMenorCarga implements EstrategiaAsignacion {

    @Override
    public Optional<Tecnico> elegir(List<Tecnico> tecnicos, Solicitud solicitud) {
        Tecnico mejor = null;
        for (Tecnico tecnico : tecnicos) {
            if (tecnico.puedeAtender(solicitud) && tecnico.tieneCapacidad()) {
                if (mejor == null || tecnico.getCargaActual() < mejor.getCargaActual()) {
                    mejor = tecnico;
                }
            }
        }
        return Optional.ofNullable(mejor);
    }
}
