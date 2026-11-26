// Une una materia solicitada con la preferencia del estudiante.
public class Solicitud {
    Materia materia;
    String profesorPreferidoId; // Cadena vacia si no tiene preferencia.

    public Solicitud(Materia materia, String profesorPreferidoId) {
        this.materia = materia;
        this.profesorPreferidoId = profesorPreferidoId;
    }

    public boolean cumplePreferencia(Grupo grupo) {
        return !profesorPreferidoId.isEmpty()
                && profesorPreferidoId.equals(grupo.profesor.id);
    }
}
