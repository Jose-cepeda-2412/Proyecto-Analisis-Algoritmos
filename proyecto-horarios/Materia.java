import java.util.ArrayList;

// TAD: una materia tiene varias opciones de grupo.
public class Materia {
    String id;
    String nombre;
    ArrayList<Grupo> grupos;

    public Materia(String id, String nombre) {
        this.id = id;
        this.nombre = nombre;
        grupos = new ArrayList<Grupo>();
    }

    public void agregarGrupo(Grupo grupo) {
        grupos.add(grupo);
    }
}
