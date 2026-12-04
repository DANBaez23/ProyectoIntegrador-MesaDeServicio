package mesa.dominio;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class SolicitudTest {
    private final Cliente cliente = new Cliente("C-1", "Laura", "laura@colegio.edu.co");

    @Test
    void creaSolicitudValidaEnEstadoAbierta() { // RF-01, RN-01
        Solicitud solicitud = assertDoesNotThrow(
                () -> new Solicitud("S-1", cliente, "No abre el correo", Prioridad.MEDIA));
        assertAll(
                () -> assertEquals("S-1", solicitud.getCodigo()),
                () -> assertEquals(EstadoSolicitud.ABIERTA, solicitud.getEstado()),
                () -> assertNull(solicitud.getTecnico()),
                () -> assertEquals(1, solicitud.getHistorial().size()));
    }

    @Test
    void rechazaTituloVacioYClienteNulo() { // RN-01 (entradas inválidas)
        IllegalArgumentException sinTitulo = assertThrows(IllegalArgumentException.class,
                () -> new Solicitud("S-1", cliente, "  ", Prioridad.BAJA));
        assertThrows(IllegalArgumentException.class,
                () -> new Solicitud("S-1", null, "Falla de red", Prioridad.BAJA));
        assertEquals("El título de la solicitud no puede estar vacío", sinTitulo.getMessage());
    }

    @Test
    void vencimientoRespetaElLimiteExactoDeLaPrioridad() { // RN-05 (límites)
        Solicitud critica = new Solicitud("S-2", cliente, "Servidor caído", Prioridad.CRITICA);
        assertAll(
                () -> assertFalse(critica.estaVencida(4)),
                () -> assertTrue(critica.estaVencida(5)),
                () -> assertThrows(IllegalArgumentException.class, () -> critica.estaVencida(-1)));
    }

    @Test
    void noPermiteEscalarDosVecesYConservaElEstado() { // RN-04
        Solicitud solicitud = new Solicitud("S-3", cliente, "Proyector", Prioridad.MEDIA);
        Tecnico nivel1 = new TecnicoNivel1("T-1", "Ana", 2);
        Tecnico nivel2 = new TecnicoNivel2("T-2", "Marta", 1);
        nivel1.asignar(solicitud);
        solicitud.escalar();
        nivel2.asignar(solicitud);

        EscalamientoNoPermitidoException ex = assertThrows(
                EscalamientoNoPermitidoException.class, solicitud::escalar);

        assertAll(
                () -> assertEquals("S-3", ex.getCodigoSolicitud()),
                () -> assertEquals(EstadoSolicitud.ASIGNADA, solicitud.getEstado()),
                () -> assertSame(nivel2, solicitud.getTecnico()),
                () -> assertEquals(1, nivel2.getCargaActual()));
    }

    @Test
    void noPermiteCerrarUnaSolicitudSinAsignar() { // RN-06
        Solicitud solicitud = new Solicitud("S-4", cliente, "Teclado", Prioridad.BAJA);
        assertThrows(IllegalStateException.class, solicitud::cerrar);
        assertEquals(EstadoSolicitud.ABIERTA, solicitud.getEstado());
    }

    @Test
    void elHistorialNoSeExponeParaModificacion() { // invariante: colecciones no expuestas
        Solicitud solicitud = new Solicitud("S-5", cliente, "Mouse", Prioridad.BAJA);
        solicitud.getHistorial().add("Evento falso");
        assertEquals(1, solicitud.getHistorial().size());
    }
}
