import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;

// Carga los cuatro archivos. No necesita ninguna biblioteca externa.
public class DatosCSV {
    ArrayList<Estudiante> estudiantes = new ArrayList<Estudiante>();
    ArrayList<Materia> materias = new ArrayList<Materia>();
    private HashMap<String, Estudiante> estudiantesPorId = new HashMap<String, Estudiante>();
    private HashMap<String, Materia> materiasPorId = new HashMap<String, Materia>();
    private HashMap<String, Grupo> gruposPorId = new HashMap<String, Grupo>();
    private HashMap<String, Profesor> profesoresPorId = new HashMap<String, Profesor>();

    public static DatosCSV cargar(String carpeta) throws IOException {
        // Se construyen datos nuevos: una carga fallida no modifica los anteriores.
        DatosCSV datos = new DatosCSV();
        datos.cargarEstudiantes(Paths.get(carpeta, "estudiantes.csv"));
        datos.cargarMaterias(Paths.get(carpeta, "materias.csv"));
        datos.cargarGrupos(Paths.get(carpeta, "grupos.csv"));
        datos.cargarSolicitudes(Paths.get(carpeta, "solicitudes.csv"));
        return datos;
    }

    private ArrayList<String[]> leer(Path archivo, String encabezado) throws IOException {
        ArrayList<String[]> filas = new ArrayList<String[]>();
        try (BufferedReader lector = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            String primera = lector.readLine();
            if (primera == null || !primera.replace("\uFEFF", "").trim().equals(encabezado)) {
                throw new IOException("Encabezado incorrecto en " + archivo + ". Se esperaba: " + encabezado);
            }
            String linea;
            int numero = 1;
            int columnas = encabezado.split(",").length;
            while ((linea = lector.readLine()) != null) {
                numero++;
                if (linea.trim().isEmpty()) {
                    continue;
                }
                // -1 conserva la ultima columna aunque este vacia.
                String[] campos = linea.split(",", -1);
                if (campos.length != columnas || linea.contains("\"")) {
                    throw new IOException("CSV simple incorrecto: " + archivo + ", linea " + numero);
                }
                for (int i = 0; i < campos.length; i++) {
                    campos[i] = campos[i].trim();
                    boolean preferenciaVacia = encabezado.endsWith("profesorPreferidoId") && i == 2;
                    if (campos[i].isEmpty() && !preferenciaVacia) {
                        throw new IOException("Campo obligatorio vacio en " + archivo + ", linea " + numero);
                    }
                }
                filas.add(campos);
            }
        }
        return filas;
    }

    private void cargarEstudiantes(Path archivo) throws IOException {
        for (String[] c : leer(archivo, "id,nombre")) {
            if (estudiantesPorId.containsKey(c[0])) {
                throw new IOException("Estudiante repetido: " + c[0]);
            }
            Estudiante estudiante = new Estudiante(c[0], c[1]);
            estudiantes.add(estudiante);
            estudiantesPorId.put(c[0], estudiante);
        }
    }

    private void cargarMaterias(Path archivo) throws IOException {
        for (String[] c : leer(archivo, "id,nombre")) {
            if (materiasPorId.containsKey(c[0])) {
                throw new IOException("Materia repetida: " + c[0]);
            }
            Materia materia = new Materia(c[0], c[1]);
            materias.add(materia);
            materiasPorId.put(c[0], materia);
        }
    }

    private void cargarGrupos(Path archivo) throws IOException {
        String encabezado = "grupoId,materiaId,profesorId,profesorNombre,dia,bloque";
        for (String[] c : leer(archivo, encabezado)) {
            Materia materia = materiasPorId.get(c[1]);
            if (materia == null) {
                throw new IOException("Materia inexistente en grupo " + c[0]);
            }
            int dia;
            int franja;
            try {
                dia = Integer.parseInt(c[4]);
                franja = Integer.parseInt(c[5]);
            } catch (NumberFormatException e) {
                throw new IOException("Dia y bloque deben ser numeros en grupo " + c[0]);
            }
            if (dia < 1 || dia > 5 || franja < 1 || franja > 3) {
                throw new IOException("Dia fuera de 1-5 o bloque fuera de 1-3 en grupo " + c[0]);
            }
            Profesor profesor = profesoresPorId.get(c[2]);
            if (profesor == null) {
                profesor = new Profesor(c[2], c[3]);
                profesoresPorId.put(c[2], profesor);
            } else if (!profesor.nombre.equals(c[3])) {
                throw new IOException("Nombres diferentes para el profesor " + c[2]);
            }
            Grupo grupo = gruposPorId.get(c[0]);
            if (grupo == null) {
                grupo = new Grupo(c[0], c[1], profesor);
                gruposPorId.put(c[0], grupo);
                materia.agregarGrupo(grupo);
            } else if (!grupo.materiaId.equals(c[1]) || !grupo.profesor.id.equals(c[2])) {
                throw new IOException("Materia o profesor inconsistentes en grupo " + c[0]);
            }
            for (BloqueHorario bloque : grupo.bloques) {
                if (bloque.dia == dia - 1 && bloque.franja == franja - 1) {
                    throw new IOException("Bloque repetido en grupo " + c[0]);
                }
            }
            grupo.agregarBloque(new BloqueHorario(dia - 1, franja - 1));
        }
    }

    private void cargarSolicitudes(Path archivo) throws IOException {
        for (String[] c : leer(archivo, "estudianteId,materiaId,profesorPreferidoId")) {
            Estudiante estudiante = estudiantesPorId.get(c[0]);
            Materia materia = materiasPorId.get(c[1]);
            if (estudiante == null || materia == null) {
                throw new IOException("Estudiante o materia inexistentes en solicitud " + c[0] + "," + c[1]);
            }
            for (Solicitud solicitud : estudiante.solicitudes) {
                if (solicitud.materia.id.equals(c[1])) {
                    throw new IOException("Materia repetida para estudiante " + c[0]);
                }
            }
            // Una preferencia sin grupo disponible es valida: es flexible.
            estudiante.agregarSolicitud(new Solicitud(materia, c[2]));
        }
    }

    public Estudiante buscarEstudiante(String id) {
        return estudiantesPorId.get(id);
    }
}
