package mesa.aplicacion;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Optional;
import mesa.dominio.Cliente;
import mesa.dominio.EstadoSolicitud;
import mesa.dominio.Prioridad;
import mesa.dominio.SinTecnicoDisponibleException;
import mesa.dominio.Solicitud;
import mesa.dominio.SolicitudNoEncontradaException;
import mesa.dominio.Tecnico;
import mesa.dominio.TecnicoNivel1;
import mesa.dominio.TecnicoNivel2;
import mesa.infraestructura.RepositorioMemoria;
import org.junit.jupiter.api.Test;

class MesaDeServiciosTest {
    private final Cliente cliente = new Cliente("C-1", "Laura", "laura@colegio.edu.co");

    /** Doble de prueba: se comporta como un repositorio hasta que se le ordena fallar. */
    private static class RepositorioQueFalla implements RepositorioSolicitudes {
        private final RepositorioMemoria base = new RepositorioMemoria();
        private boolean fallar = false;

        @Override
        public void guardar(Solicitud solicitud) {
            if (fallar) {
                throw new PersistenciaException("Fallo simulado", new RuntimeException("disco no disponible"));
            }
            base.guardar(solicitud);
        }

        @Override
        public Optional<Solicitud> buscarPorCodigo(String codigo) {
            return base.buscarPorCodigo(codigo);
        }
    }

    @Test
    void flujoCompletoCreaAsignaEscalaReasignaYCierra() { // RF-01..RF-06 (integración dominio + aplicación + repositorio)
        MesaDeServicios mesa = new MesaDeServicios(new RepositorioMemoria(), new AsignacionMenorCarga());
        Tecnico ana = new TecnicoNivel1("T-1", "Ana", 2);
        Tecnico marta = new TecnicoNivel2("T-2", "Marta", 1);
        mesa.registrarTecnico(ana);
        mesa.registrarTecnico(marta);

        mesa.crearSolicitud("S-1", cliente, "No abre el correo", Prioridad.MEDIA);
        Tecnico primero = mesa.asignar("S-1");
        mesa.escalar("S-1");
        Tecnico segundo = mesa.asignar("S-1");
        mesa.cerrar("S-1");

        Solicitud solicitud = mesa.buscar("S-1");
        assertAll(
                () -> assertSame(ana, primero),
                () -> assertSame(marta, segundo),
                () -> assertEquals(EstadoSolicitud.CERRADA, solicitud.getEstado()),
                () -> assertEquals(0, ana.getCargaActual()),
                () -> assertEquals(0, marta.getCargaActual()),
                () -> assertEquals("Cerrada", solicitud.getHistorial().get(solicitud.getHistorial().size() - 1)));
    }

    @Test
    void sinTecnicoDisponibleLanzaExcepcionDeDominioYNoCambiaElEstado() { // RN-02
        MesaDeServicios mesa = new MesaDeServicios(new RepositorioMemoria(), new AsignacionPrimerDisponible());
        mesa.registrarTecnico(new TecnicoNivel1("T-1", "Ana", 2));
        mesa.crearSolicitud("S-1", cliente, "Servidor caído", Prioridad.CRITICA);

        SinTecnicoDisponibleException ex = assertThrows(
                SinTecnicoDisponibleException.class, () -> mesa.asignar("S-1"));

        assertAll(
                () -> assertEquals("S-1", ex.getCodigoSolicitud()),
                () -> assertEquals(EstadoSolicitud.ABIERTA, mesa.buscar("S-1").getEstado()));
    }

    @Test
    void buscarUnCodigoInexistenteLanzaSolicitudNoEncontrada() { // RF-02
        MesaDeServicios mesa = new MesaDeServicios(new RepositorioMemoria(), new AsignacionMenorCarga());
        SolicitudNoEncontradaException ex = assertThrows(
                SolicitudNoEncontradaException.class, () -> mesa.asignar("S-99"));
        assertEquals("S-99", ex.getCodigo());
    }

    @Test
    void rechazaUnCodigoDuplicado() { // RN-07
        MesaDeServicios mesa = new MesaDeServicios(new RepositorioMemoria(), new AsignacionMenorCarga());
        mesa.crearSolicitud("S-1", cliente, "Correo", Prioridad.BAJA);
        assertThrows(IllegalArgumentException.class,
                () -> mesa.crearSolicitud("S-1", cliente, "Otro", Prioridad.BAJA));
    }

    @Test
    void siFallaElGuardadoSeCompensaYLaSolicitudQuedaComoEstaba() { // RF-07, garantía fuerte
        RepositorioQueFalla repositorio = new RepositorioQueFalla();
        MesaDeServicios mesa = new MesaDeServicios(repositorio, new AsignacionMenorCarga());
        Tecnico ana = new TecnicoNivel1("T-1", "Ana", 2);
        mesa.registrarTecnico(ana);
        mesa.crearSolicitud("S-1", cliente, "Correo", Prioridad.MEDIA);
        repositorio.fallar = true;

        PersistenciaException ex = assertThrows(PersistenciaException.class, () -> mesa.asignar("S-1"));

        Solicitud solicitud = mesa.buscar("S-1");
        assertAll(
                () -> assertEquals("disco no disponible", ex.getCause().getMessage()),
                () -> assertEquals(EstadoSolicitud.ABIERTA, solicitud.getEstado()),
                () -> assertNull(solicitud.getTecnico()),
                () -> assertEquals(0, ana.getCargaActual()));
    }
}
