package mesa.infraestructura;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import mesa.aplicacion.PersistenciaException;
import mesa.aplicacion.RepositorioSolicitudes;
import mesa.dominio.Cliente;
import mesa.dominio.Prioridad;
import mesa.dominio.Solicitud;
import org.junit.jupiter.api.Test;

class RepositorioTest {
    private final Cliente cliente = new Cliente("C-1", "Laura", "laura@colegio.edu.co");

    @Test
    void ambosRepositoriosCumplenElMismoContrato() throws IOException { // RF-07 (contrato + try-with-resources)
        Path respaldo = Files.createTempFile("mesa-respaldo", ".txt");
        try {
            RepositorioArchivo archivo = new RepositorioArchivo(respaldo);
            RepositorioSolicitudes[] repositorios = { new RepositorioMemoria(), archivo };
            Solicitud solicitud = new Solicitud("S-1", cliente, "Correo", Prioridad.MEDIA);

            for (RepositorioSolicitudes repositorio : repositorios) {
                repositorio.guardar(solicitud);
                assertSame(solicitud, repositorio.buscarPorCodigo("S-1").get());
                assertTrue(repositorio.buscarPorCodigo("S-99").isEmpty());
            }
            assertEquals("S-1;ABIERTA;MEDIA", archivo.leerLineas().get(0));
        } finally {
            Files.deleteIfExists(respaldo);
        }
    }

    @Test
    void unFalloDeEscrituraSeTraduceConservandoLaCausa() { // RF-07, política de errores
        RepositorioArchivo repositorio = new RepositorioArchivo(Path.of("no-existe", "respaldo.txt"));
        Solicitud solicitud = new Solicitud("S-1", cliente, "Correo", Prioridad.MEDIA);

        PersistenciaException ex = assertThrows(PersistenciaException.class,
                () -> repositorio.guardar(solicitud));

        assertAll(
                () -> assertTrue(ex.getCause() instanceof IOException),
                () -> assertTrue(repositorio.buscarPorCodigo("S-1").isEmpty()));
    }
}
