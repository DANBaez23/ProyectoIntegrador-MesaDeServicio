package mesa.presentacion;

import java.nio.file.Path;
import mesa.aplicacion.AsignacionMenorCarga;
import mesa.aplicacion.MesaDeServicios;
import mesa.aplicacion.PersistenciaException;
import mesa.aplicacion.RepositorioSolicitudes;
import mesa.dominio.Cliente;
import mesa.dominio.EscalamientoNoPermitidoException;
import mesa.dominio.Prioridad;
import mesa.dominio.SinTecnicoDisponibleException;
import mesa.dominio.SolicitudNoEncontradaException;
import mesa.dominio.Tecnico;
import mesa.dominio.TecnicoNivel1;
import mesa.dominio.TecnicoNivel2;
import mesa.infraestructura.RepositorioArchivo;
import mesa.infraestructura.RepositorioMemoria;

/**
 * Capa de interfaz (demostración). Es el único lugar que convierte excepciones en mensajes
 * para el usuario y el único que registra el detalle técnico (una sola vez).
 */
public class ConsolaMesa {
    private static int contadorIncidentes = 0;

    public static void main(String[] args) {
        try {
            escenarioExitoso();
            escenarioFalloDeNegocio();
            escenarioFalloTecnico();
        } catch (Exception e) { // límite del programa: evita que un fallo no anticipado lo derribe
            String incidente = nuevoIncidente();
            System.err.println("[" + incidente + "] Error inesperado: " + e);
            System.out.println("Ocurrió un error inesperado. Incidente: " + incidente);
        }
    }

    private static MesaDeServicios crearMesa(RepositorioSolicitudes repositorio) {
        MesaDeServicios mesa = new MesaDeServicios(repositorio, new AsignacionMenorCarga());
        mesa.registrarTecnico(new TecnicoNivel1("T-1", "Ana", 2));
        mesa.registrarTecnico(new TecnicoNivel1("T-2", "Luis", 2));
        mesa.registrarTecnico(new TecnicoNivel2("T-3", "Marta", 1));
        return mesa;
    }

    private static void escenarioExitoso() {
        System.out.println("=== Escenario 1: flujo exitoso ===");
        MesaDeServicios mesa = crearMesa(new RepositorioMemoria());
        Cliente cliente = new Cliente("C-1", "Laura Gómez", "laura@colegio.edu.co");

        mesa.crearSolicitud("S-1", cliente, "No abre el correo", Prioridad.MEDIA);
        Tecnico primero = mesa.asignar("S-1");
        System.out.println("S-1 asignada a " + primero.getNombre() + " (nivel " + primero.getNivel() + ")");

        mesa.escalar("S-1");
        System.out.println("S-1 escalada. Estado: " + mesa.buscar("S-1").getEstado());

        Tecnico segundo = mesa.asignar("S-1");
        System.out.println("S-1 reasignada a " + segundo.getNombre() + " (nivel " + segundo.getNivel() + ")");

        mesa.cerrar("S-1");
        System.out.println("S-1 cerrada. Historial: " + mesa.buscar("S-1").getHistorial());
    }

    private static void escenarioFalloDeNegocio() {
        System.out.println("\n=== Escenario 2: fallos de negocio controlados ===");
        MesaDeServicios mesa = crearMesa(new RepositorioMemoria());
        Cliente cliente = new Cliente("C-2", "Pedro Ruiz", "pedro@colegio.edu.co");
        mesa.crearSolicitud("S-5", cliente, "Proyector sin imagen", Prioridad.MEDIA);
        mesa.crearSolicitud("S-6", cliente, "Servidor de notas caído", Prioridad.CRITICA);
        mesa.asignar("S-5");
        mesa.escalar("S-5");
        mesa.asignar("S-5"); // ahora Marta (única de nivel 2) está al máximo de su capacidad

        try {
            mesa.asignar("S-6");
        } catch (SinTecnicoDisponibleException e) {
            System.out.println("Aviso al usuario: " + e.getMessage());
        } finally {
            System.out.println("(controles habilitados)");
        }

        try {
            mesa.escalar("S-5");
        } catch (EscalamientoNoPermitidoException e) {
            System.out.println("Aviso al usuario: " + e.getMessage());
        } finally {
            System.out.println("(controles habilitados)");
        }
    }

    private static void escenarioFalloTecnico() {
        System.out.println("\n=== Escenario 3: fallo técnico traducido ===");
        // La carpeta "no-existe" hace que la escritura del respaldo falle con IOException.
        RepositorioSolicitudes repositorio = new RepositorioArchivo(Path.of("no-existe", "respaldo.txt"));
        MesaDeServicios mesa = crearMesa(repositorio);
        Cliente cliente = new Cliente("C-3", "Sofía Díaz", "sofia@colegio.edu.co");

        try {
            mesa.crearSolicitud("S-9", cliente, "Impresora sin tinta", Prioridad.BAJA);
        } catch (PersistenciaException e) {
            String incidente = nuevoIncidente();
            System.err.println("[" + incidente + "] " + e.getMessage() + " | causa: " + e.getCause());
            System.out.println("El servicio no está disponible en este momento. Incidente: " + incidente);
        } finally {
            System.out.println("(controles habilitados)");
        }

        try {
            mesa.buscar("S-9");
        } catch (SolicitudNoEncontradaException e) {
            System.out.println("Verificación de estado: " + e.getMessage() + " (no quedó un objeto a medias)");
        }
    }

    private static String nuevoIncidente() {
        contadorIncidentes++;
        return "INC-00" + contadorIncidentes;
    }
}
