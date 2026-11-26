import java.util.ArrayList;

// TAD: guarda el estudiante y las materias que desea cursar.
public class Estudiante {
    String id;
    String nombre;
    ArrayList<Solicitud> solicitudes;

    public Estudiante(String id, String nombre) {
        this.id = id;
        this.nombre = nombre;
        solicitudes = new ArrayList<Solicitud>();
    }

    public void agregarSolicitud(Solicitud solicitud) {
        solicitudes.add(solicitud);
    }
}
