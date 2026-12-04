package mesa.dominio;

/** Persona que reporta la solicitud. Es inmutable: todos sus atributos son final. */
public final class Cliente {
    private final String id;
    private final String nombre;
    private final String correo;

    public Cliente(String id, String nombre, String correo) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("El id del cliente no puede estar vacío");
        }
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del cliente no puede estar vacío");
        }
        if (correo == null || !correo.contains("@")) {
            throw new IllegalArgumentException("El correo del cliente no es válido");
        }
        this.id = id;
        this.nombre = nombre;
        this.correo = correo;
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }
}
