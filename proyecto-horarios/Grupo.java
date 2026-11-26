import java.util.ArrayList;

// TAD: una alternativa para cursar una materia.
public class Grupo {
    String id;
    String materiaId;
    Profesor profesor;
    ArrayList<BloqueHorario> bloques;

    public Grupo(String id, String materiaId, Profesor profesor) {
        this.id = id;
        this.materiaId = materiaId;
        this.profesor = profesor;
        bloques = new ArrayList<BloqueHorario>();
    }

    public void agregarBloque(BloqueHorario bloque) {
        bloques.add(bloque);
    }
}
