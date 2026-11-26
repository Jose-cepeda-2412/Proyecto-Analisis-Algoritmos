// TAD: una clase ocupa un dia y una franja de dos horas.
public class BloqueHorario {
    // En Java los indices empiezan en 0.
    int dia;     // 0: lunes, ..., 4: viernes.
    int franja;  // 0: 7-9, 1: 9-11, 2: 11-13.

    public BloqueHorario(int dia, int franja) {
        this.dia = dia;
        this.franja = franja;
    }
}
