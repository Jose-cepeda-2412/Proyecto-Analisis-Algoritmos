import java.util.ArrayList;

// TAD: resultado completo de la generacion.
public class Horario {
    ArrayList<Grupo> grupos = new ArrayList<Grupo>();
    boolean[][] ocupados = new boolean[5][3];
    int preferencias;
    int bloquesLibres;
    int puntuacion;

    public void agregarGrupo(Grupo grupo) {
        grupos.add(grupo);
        for (BloqueHorario bloque : grupo.bloques) {
            ocupados[bloque.dia][bloque.franja] = true;
        }
    }
    // Cuenta la cantidad total de bloques libres entre clases durante la semana.
    public static int contarLibres(boolean[][] ocupados) {

        // Contador de bloques libres acumulados durante la semana.
        int libres = 0;

        // Recorrer los 5 días de la semana (lunes a viernes).
        for (int dia = 0; dia < 5; dia++) {

            // Guardan la posición de la primera y última clase del día.
            // Se inicializan en -1 porque aún no se ha encontrado ninguna clase.
            int primero = -1;
            int ultimo = -1;
            // Recorrer las 3 franjas horarias del día.
            for (int franja = 0; franja < 3; franja++) {

                // Si la posición es true, significa que hay una clase.
                if (ocupados[dia][franja]) {

                    // Si todavía no se ha encontrado una clase,
                    // guardar esta posición como la primera clase del día.
                    if (primero == -1) {
                        primero = franja;
                    }

                    // Actualizar la posición de la última clase encontrada.
                    // Al terminar el recorrido, tendrá la última clase del día.
                    ultimo = franja;
                }
            }
            // Verificar que el día tenga al menos una clase.
            if (primero != -1) {
                // Recorrer únicamente las franjas que están entre
                // la primera y la última clase, sin incluirlas.
                for (int franja = primero + 1; franja < ultimo; franja++) {
                    // Si la posición es false, significa que existe
                    // un bloque libre entre clases.
                    if (!ocupados[dia][franja]) {
                        libres++;
                    }
                }
            }
        }
        // Retornar la cantidad total de bloques libres de la semana.
        return libres;
    }
}
