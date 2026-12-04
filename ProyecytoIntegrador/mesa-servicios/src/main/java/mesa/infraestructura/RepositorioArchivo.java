package mesa.infraestructura;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import mesa.aplicacion.PersistenciaException;
import mesa.aplicacion.RepositorioSolicitudes;
import mesa.dominio.Solicitud;

/**
 * Implementación 2 del repositorio: además del mapa en memoria, deja una línea de respaldo
 * en un archivo. Usa try-with-resources y traduce IOException a PersistenciaException.
 */
public class RepositorioArchivo implements RepositorioSolicitudes {
    private final Path ruta;
    private final Map<String, Solicitud> solicitudes = new HashMap<>();

    public RepositorioArchivo(Path ruta) {
        if (ruta == null) {
            throw new IllegalArgumentException("La ruta del archivo no puede ser nula");
        }
        this.ruta = ruta;
    }

    @Override
    public void guardar(Solicitud solicitud) {
        if (solicitud == null) {
            throw new IllegalArgumentException("La solicitud no puede ser nula");
        }
        try (BufferedWriter escritor = Files.newBufferedWriter(ruta,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            escritor.write(solicitud.getCodigo() + ";" + solicitud.getEstado()
                    + ";" + solicitud.getPrioridad());
            escritor.newLine();
        } catch (IOException e) {
            throw new PersistenciaException(
                    "No fue posible guardar la solicitud " + solicitud.getCodigo(), e);
        }
        // Solo se actualiza el mapa si la escritura terminó bien.
        solicitudes.put(solicitud.getCodigo(), solicitud);
    }

    @Override
    public Optional<Solicitud> buscarPorCodigo(String codigo) {
        return Optional.ofNullable(solicitudes.get(codigo));
    }

    /** Lee el archivo de respaldo (mismo patrón try-with-resources del TG-07). */
    public List<String> leerLineas() {
        try (BufferedReader lector = Files.newBufferedReader(ruta)) {
            List<String> lineas = new ArrayList<>();
            String linea;
            while ((linea = lector.readLine()) != null) {
                lineas.add(linea);
            }
            return lineas;
        } catch (IOException e) {
            throw new PersistenciaException("No fue posible leer el respaldo de solicitudes", e);
        }
    }
}
