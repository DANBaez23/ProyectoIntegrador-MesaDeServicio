package mesa.dominio;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class TecnicoTest {
    private final Cliente cliente = new Cliente("C-1", "Laura", "laura@colegio.edu.co");

    @Test
    void contratoPolimorficoDeLosTecnicosPorNivel() { // RF-04 (sustitución por supertipo)
        Tecnico[] tecnicos = { new TecnicoNivel1("T-1", "Ana", 2), new TecnicoNivel2("T-2", "Marta", 2) };
        Solicitud critica = new Solicitud("S-1", cliente, "Servidor caído", Prioridad.CRITICA);
        Solicitud media = new Solicitud("S-2", cliente, "Correo", Prioridad.MEDIA);
        tecnicos[0].asignar(media);
        media.escalar(); // ya escalada: el nivel 1 no puede volver a atenderla

        assertAll(
                () -> assertFalse(tecnicos[0].puedeAtender(critica)),
                () -> assertTrue(tecnicos[1].puedeAtender(critica)),
                () -> assertFalse(tecnicos[0].puedeAtender(media)),
                () -> assertTrue(tecnicos[1].puedeAtender(media)));
    }

    @Test
    void noSuperaSuCapacidadYNoDejaLaSolicitudAMedias() { // RN-03
        Tecnico tecnico = new TecnicoNivel1("T-1", "Ana", 1);
        Solicitud primera = new Solicitud("S-1", cliente, "Correo", Prioridad.BAJA);
        Solicitud segunda = new Solicitud("S-2", cliente, "Mouse", Prioridad.BAJA);
        tecnico.asignar(primera);

        assertThrows(IllegalStateException.class, () -> tecnico.asignar(segunda));

        assertAll(
                () -> assertEquals(1, tecnico.getCargaActual()),
                () -> assertEquals(EstadoSolicitud.ABIERTA, segunda.getEstado()),
                () -> assertNull(segunda.getTecnico()));
    }
}
