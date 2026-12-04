package mesa.aplicacion;

import java.util.List;
import java.util.Optional;
import mesa.dominio.Solicitud;
import mesa.dominio.Tecnico;

/** Elige el primer técnico (en orden de registro) que pueda atender y tenga capacidad. */
public class AsignacionPrimerDisponible implements EstrategiaAsignacion {

    @Override
    public Optional<Tecnico> elegir(List<Tecnico> tecnicos, Solicitud solicitud) {
        for (Tecnico tecnico : tecnicos) {
            if (tecnico.puedeAtender(solicitud) && tecnico.tieneCapacidad()) {
                return Optional.of(tecnico);
            }
        }
        return Optional.empty();
    }
}
