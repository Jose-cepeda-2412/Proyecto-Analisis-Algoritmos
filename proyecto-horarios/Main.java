import java.io.IOException;
import java.util.Scanner;

public class Main {
    private static Scanner teclado = new Scanner(System.in);
    private static String[] dias = {"Lunes", "Martes", "Miercoles", "Jueves", "Viernes"};
    private static String[] franjas = {"07:00-09:00", "09:00-11:00", "11:00-13:00"};

    public static void main(String[] args) {
        DatosCSV datos = null;
        while (true) {
            System.out.println("\nGENERADOR DE HORARIOS");
            System.out.println("1. Cargar archivos CSV");
            System.out.println("2. Consultar estudiantes y materias");
            System.out.println("3. Generar horario de un estudiante");
            System.out.println("4. Generar horarios de todos los estudiantes");
            System.out.println("0. Salir");
            String opcion = leer("Opcion: ");
            if (opcion.equals("0")) {
                break;
            }
            if (opcion.equals("1")) {
                String carpeta = leer("Carpeta de los CSV (Enter para datos): ");
                if (carpeta.isEmpty()) {
                    carpeta = "proyecto-horarios/datos";
                }
                try {
                    datos = DatosCSV.cargar(carpeta);
                    System.out.println("Datos cargados correctamente.");
                } catch (IOException e) {
                    System.out.println("No se pudo cargar: " + e.getMessage());
                }
            } else if (opcion.equals("2") || opcion.equals("3") || opcion.equals("4")) {
                if (datos == null) {
                    System.out.println("Primero carga los archivos con la opcion 1.");
                    continue;
                }
                if (opcion.equals("2")) {
                    consultar(datos);
                    continue;
                }
                int nivel = pedirNivel();
                if (nivel == 0) {
                    continue;
                }
                if (opcion.equals("3")) {
                    Estudiante estudiante = datos.buscarEstudiante(leer("Id del estudiante: "));
                    if (estudiante == null) {
                        System.out.println("El estudiante no existe.");
                    } else {
                        generarYMostrar(estudiante, nivel);
                    }
                } else {
                    int generados = 0;
                    for (Estudiante estudiante : datos.estudiantes) {
                        if (generarYMostrar(estudiante, nivel)) {
                            generados++;
                        }
                    }
                    System.out.println("Resumen: " + generados + " horarios generados de "
                            + datos.estudiantes.size() + " estudiantes.");
                }
            } else {
                System.out.println("Opcion no valida.");
            }
        }
        teclado.close();
    }

    private static String leer(String mensaje) {
        System.out.print(mensaje);
        // Si termina la entrada, salir sin producir un error.
        if (!teclado.hasNextLine()) {
            return "0";
        }
        return teclado.nextLine().trim();
    }

    private static int pedirNivel() {
        System.out.println("1. Sin cruces: encontrar un horario completo");
        System.out.println("2. Profesores: maximizar preferencias");
        System.out.println("3. Tiempos libres: maximizar preferencias - huecos");
        String opcion = leer("Nivel: ");
        if (opcion.equals("1") || opcion.equals("2") || opcion.equals("3")) {
            return Integer.parseInt(opcion);
        }
        System.out.println("Nivel no valido.");
        return 0;
    }

    private static void consultar(DatosCSV datos) {
        for (Estudiante estudiante : datos.estudiantes) {
            System.out.println("Estudiante " + estudiante.id + ": " + estudiante.nombre);
            for (Solicitud solicitud : estudiante.solicitudes) {
                String preferido = solicitud.profesorPreferidoId;
                if (preferido.isEmpty()) {
                    preferido = "sin preferencia";
                }
                System.out.println("  " + solicitud.materia.nombre + " | profesor preferido: " + preferido);
            }
        }
        for (Materia materia : datos.materias) {
            System.out.println("Materia " + materia.id + ": " + materia.nombre);
            for (Grupo grupo : materia.grupos) {
                System.out.println("  Grupo " + grupo.id + " | " + grupo.profesor.nombre);
                for (BloqueHorario bloque : grupo.bloques) {
                    System.out.println("    " + dias[bloque.dia] + " " + franjas[bloque.franja]);
                }
            }
        }
    }

    private static boolean generarYMostrar(Estudiante estudiante, int nivel) {
        System.out.println("\nEstudiante " + estudiante.id + ": " + estudiante.nombre);
        if (estudiante.solicitudes.isEmpty()) {
            System.out.println("No tiene materias solicitadas.");
            return false;
        }
        GeneradorHorarios generador = new GeneradorHorarios();
        Horario horario = generador.generar(estudiante, nivel);
        if (horario == null) {
            System.out.println("No existe un horario completo sin cruces.");
        } else {
            for (int i = 0; i < horario.grupos.size(); i++) {
                Grupo grupo = horario.grupos.get(i);
                Materia materia = estudiante.solicitudes.get(i).materia;
                System.out.println(materia.nombre + " | Grupo " + grupo.id + " | " + grupo.profesor.nombre);
                for (BloqueHorario bloque : grupo.bloques) {
                    System.out.println("  " + dias[bloque.dia] + " " + franjas[bloque.franja]);
                }
            }
            System.out.println("Preferencias satisfechas F: " + horario.preferencias);
            System.out.println("Bloques libres entre clases L: " + horario.bloquesLibres);
            System.out.println("Puntuacion F-L: " + horario.puntuacion);
            System.out.println("Objetivo aplicado: nivel " + nivel);
        }
        System.out.println("Estados calculados: " + generador.estadosCalculados);
        System.out.println("Estados reutilizados: " + generador.estadosReutilizados);
        System.out.println("Grupos revisados: " + generador.gruposRevisados);
        System.out.printf("Tiempo del algoritmo: %.3f ms%n", generador.tiempoNanosegundos / 1000000.0);
        return horario != null;
    }
}
