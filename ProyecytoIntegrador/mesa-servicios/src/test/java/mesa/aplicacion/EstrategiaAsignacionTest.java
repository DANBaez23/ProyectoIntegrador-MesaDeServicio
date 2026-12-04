package mesa.aplicacion;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import mesa.dominio.Cliente;
import mesa.dominio.Prioridad;
import mesa.dominio.Solicitud;
import mesa.dominio.Tecnico;
import mesa.dominio.TecnicoNivel1;
import org.junit.jupiter.api.Test;

class EstrategiaAsignacionTest {
    private final Cliente cliente = new Cliente("C-1", "Laura", "laura@colegio.edu.co");

    @Test
    void ambasEstrategiasRespetanElContratoCuandoNadiePuedeAtender() { // RF-03 (contrato de interfaz)
        EstrategiaAsignacion[] estrategias = { new AsignacionPrimerDisponible(), new AsignacionMenorCarga() };
        List<Tecnico> soloNivel1 = new ArrayList<>();
        soloNivel1.add(new TecnicoNivel1("T-1", "Ana", 2));
        Solicitud critica = new Solicitud("S-1", cliente, "Servidor caído", Prioridad.CRITICA);

        for (EstrategiaAsignacion estrategia : estrategias) {
            assertTrue(estrategia.elegir(soloNivel1, critica).isEmpty());
            assertTrue(estrategia.elegir(new ArrayList<>(), critica).isEmpty());
        }
    }

    @Test
    void lasEstrategiasSonSustituiblesPeroEligenDistinto() { // RF-03
        Tecnico cargada = new TecnicoNivel1("T-1", "Ana", 3);
        Tecnico libre = new TecnicoNivel1("T-2", "Luis", 3);
        cargada.asignar(new Solicitud("S-0", cliente, "Previa", Prioridad.BAJA));
        List<Tecnico> tecnicos = new ArrayList<>();
        tecnicos.add(cargada);
        tecnicos.add(libre);
        Solicitud nueva = new Solicitud("S-1", cliente, "Correo", Prioridad.MEDIA);

        EstrategiaAsignacion primero = new AsignacionPrimerDisponible();
        EstrategiaAsignacion menorCarga = new AsignacionMenorCarga();

        assertAll(
                () -> assertSame(cargada, primero.elegir(tecnicos, nueva).get()),
                () -> assertSame(libre, menorCarga.elegir(tecnicos, nueva).get()));
    }
}
