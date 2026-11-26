import java.util.HashMap;

public class GeneradorHorarios {

    // Valor que representa un estado en el que no es posible asignar todas las materias sin generar cruces de horario.
    private static final int SIN_SOLUCION = -1000000;
    // Estudiante al que se le generará el horario.
    private Estudiante estudiante;
    // Nivel de restricciones que se tendrá en cuenta.
    private int nivel;
    // Matriz que representa los 5 días y las 3 franjas horarias.
    // true: bloque ocupado.
    // false: bloque disponible.
    private boolean[][] ocupados;
    // Guarda la mejor puntuación obtenida para cada estado.
    // Permite reutilizar resultados sin volver a calcularlos.
    //memoria.put("2:100010000000000", 1); el 2 representa la 3 materia, los 0 y 1 representan los bloques ocupados y libres 
    //el 1 representa la mejor puntuacion obtenida para ese estado
    private HashMap<String, Integer> memoria;
    // Guarda el mejor grupo elegido en cada estado.
    // Permite reconstruir el horario al finalizar el algoritmo.
    //el string es el estado actual y el grupo es el mejor ejegido para el estado
    private HashMap<String, Grupo> decisiones;
    // Cantidad de estados nuevos que fueron calculados.
    public long estadosCalculados;
    // Cantidad de estados recuperados de la memoria.
    public long estadosReutilizados;
    // Cantidad de grupos que fueron evaluados.
    public long gruposRevisados;
    // Tiempo de ejecución del algoritmo en nanosegundos.
    public long tiempoNanosegundos;
    // Genera un horario para un estudiante según el nivel seleccionado.
    public Horario generar(Estudiante estudiante, int nivel) {
        // Verificar que el nivel ingresado sea válido.
        if (nivel < 1 || nivel > 3) {
            throw new IllegalArgumentException(
                "El nivel debe estar entre 1 y 3."
            );
        }
        // Guardar el estudiante y el nivel que se van a trabajar.
        this.estudiante = estudiante;
        this.nivel = nivel;
        // Crear una matriz inicialmente vacía,
        // donde todos los bloques están disponibles.
        ocupados = new boolean[5][3];
        // Inicializar la memoria y las decisiones para este estudiante.
        memoria = new HashMap<String, Integer>();
        decisiones = new HashMap<String, Grupo>();
        // Reiniciar los contadores de rendimiento.
        estadosCalculados = 0;
        estadosReutilizados = 0;
        gruposRevisados = 0;
        // Registrar el tiempo antes de comenzar el algoritmo.
        long inicio = System.nanoTime();
        // Comenzar la búsqueda desde la primera materia (posición 0).
        int valor = resolver(0);
        // Inicialmente no se tiene un horario como resultado.
        Horario resultado = null;
        // Si se encontró una combinación válida para todas las materias,
        // reconstruir el horario utilizando las decisiones guardadas.
        if (valor != SIN_SOLUCION) {
            resultado = reconstruir();
        }
        // Calcular el tiempo transcurrido durante la ejecución.
        tiempoNanosegundos = System.nanoTime() - inicio;
        // Retornar el horario generado.
        // Si es null, no fue posible asignar todas las materias.
        return resultado;
    }

    // Calcula la mejor puntuación posible desde la materia i,
    // teniendo en cuenta los bloques ocupados actualmente.
    private int resolver(int i) {
        // Crear una clave que identifica el estado actual,
        // utilizando la posición de la materia y la matriz de ocupación.
        //Estado = (i,O) O matriz de bloques ocupados
        String clave = crearClave(i);
        // Consultar si este estado ya fue calculado anteriormente.
        Integer guardado = memoria.get(clave);
        // Si existe un resultado guardado, reutilizarlo
        // para evitar repetir los mismos cálculos.
        if (guardado != null) {
            estadosReutilizados++;
            return guardado;
        }
        // Si no existe en memoria, se debe calcular un nuevo estado.
        estadosCalculados++;
        // CASO BASE:
        // Si i es igual a la cantidad de solicitudes,
        // significa que todas las materias ya tienen un grupo asignado.
        if (i == estudiante.solicitudes.size()) {
            // En los niveles 1 y 2 no se penalizan los bloques libres.
            int valor = 0;
            // En el nivel 3 se restan los bloques libres entre clases,
            // para favorecer los horarios con menos huecos.
            if (nivel == 3) {
                valor = -Horario.contarLibres(ocupados);
            }
            // Guardar el resultado del estado final en memoria.
            memoria.put(clave, valor);
            return valor;
        }
        // Obtener la solicitud correspondiente a la materia actual.
        Solicitud solicitud = estudiante.solicitudes.get(i);
        // Inicializar la mejor puntuación como SIN_SOLUCION,
        // porque todavía no se ha encontrado una combinación válida.
        int mejor = SIN_SOLUCION;
        // Recorrer todos los grupos disponibles de la materia actual.
        for (Grupo grupo : solicitud.materia.grupos) {
            // Incrementar el contador de grupos evaluados.
            gruposRevisados++;
            // Verificar si el grupo presenta algún cruce de horario
            // con las materias asignadas anteriormente.
            if (!esCompatible(grupo)) {
                // Si existe un cruce, descartar este grupo
                // y continuar con el siguiente.
                continue;
            }
            // Ocupar temporalmente los bloques horarios del grupo.
            marcar(grupo, true);
            // Resolver las materias restantes de forma recursiva,
            // comenzando por la siguiente materia (i + 1).
            int resto = resolver(i + 1);
            // Liberar los bloques del grupo después de evaluarlo,
            // para poder probar otras alternativas sin afectar el horario.
            marcar(grupo, false);
            // Si al elegir este grupo no fue posible asignar
            // todas las materias restantes, descartar la alternativa.
            if (resto == SIN_SOLUCION) {
                continue;
            }
            // Obtener la puntuación de las materias restantes.
            int candidato = resto;
            // En los niveles 2 y 3 se suma un punto
            // si el grupo cumple la preferencia de profesor.
            if (nivel >= 2 && solicitud.cumplePreferencia(grupo)) {
                candidato++;
            }
            // Comparar la puntuación de este grupo con
            // la mejor puntuación encontrada hasta el momento.
            if (candidato > mejor) {
                // Actualizar la mejor puntuación encontrada.
                mejor = candidato;
                // Guardar el grupo que produjo esta puntuación
                // para reconstruir posteriormente el horario.
                decisiones.put(clave, grupo);
            }
            // En el nivel 1 solamente interesa encontrar
            // un horario completo sin cruces.
            // No es necesario seguir evaluando otros grupos.
            if (nivel == 1) {
                break;
            }
        }
        // Guardar la mejor puntuación del estado actual en memoria.
        // También se guardan los estados sin solución,
        // para evitar volver a evaluar combinaciones imposibles.
        memoria.put(clave, mejor);
        // Retornar la mejor puntuación encontrada desde este estado.
        return mejor;
    }
    // Verifica si un grupo puede agregarse al horario sin generar cruces.
    private boolean esCompatible(Grupo grupo) {
        // Recorrer todos los bloques horarios del grupo.
        for (BloqueHorario bloque : grupo.bloques) {
            // Si alguno de sus bloques ya está ocupado,
            // existe un cruce con una materia asignada anteriormente.
            if (ocupados[bloque.dia][bloque.franja]) {
                // El grupo no puede agregarse al horario.
                return false;
            }
        }
        // Si ninguno de sus bloques está ocupado,
        // el grupo es compatible con el horario actual.
        return true;
    }

    // Permite ocupar o liberar todos los bloques horarios de un grupo.
    private void marcar(Grupo grupo, boolean valor) {
        // Recorrer todos los bloques horarios del grupo.
        for (BloqueHorario bloque : grupo.bloques) {
            // Si valor es true, se ocupa el bloque.
            // Si valor es false, se libera el bloque.
            ocupados[bloque.dia][bloque.franja] = valor;
        }
    }
    // Genera una clave que identifica el estado actual del algoritmo.
    private String crearClave(int i) {
        // Crear un StringBuilder para construir la clave.
        StringBuilder clave = new StringBuilder();
        // Agregar la posición de la materia actual,
        // seguida de dos puntos para separar los datos.
        clave.append(i).append(":");
        // Recorrer los 5 días de la semana.
        for (int dia = 0; dia < 5; dia++) {
            // Recorrer las 3 franjas horarias de cada día.
            for (int franja = 0; franja < 3; franja++) {
                // Si el bloque está ocupado, agregar un 1.
                if (ocupados[dia][franja]) {
                    clave.append('1');
                } else {
                    // Si el bloque está disponible, agregar un 0.
                    clave.append('0');
                }
            }
        }
        // Convertir la clave a String para utilizarla
        // como identificador en los HashMap.
        return clave.toString();
    }
    // Reconstruye el horario utilizando los mejores grupos
    // que fueron guardados durante la ejecución del algoritmo.
    private Horario reconstruir() {
        // Crear el objeto que almacenará el horario definitivo.
        Horario horario = new Horario();
        // La matriz de ocupación comienza vacía porque resolver()
        // liberó los bloques después de evaluar cada alternativa.
        // Recorrer todas las solicitudes del estudiante.
        for (int i = 0; i < estudiante.solicitudes.size(); i++) {
            // Crear la clave del estado actual y recuperar
            // el mejor grupo que fue elegido para esta materia.
            Grupo grupo = decisiones.get(crearClave(i));
            // Agregar el grupo al horario definitivo.
            horario.agregarGrupo(grupo);
            // Ocupar los bloques del grupo en la matriz del generador,
            // para obtener correctamente la clave del siguiente estado.
            marcar(grupo, true);
            // Verificar si el grupo seleccionado cumple
            // la preferencia de profesor del estudiante.
            if (estudiante.solicitudes.get(i).cumplePreferencia(grupo)) {
                // Incrementar la cantidad de preferencias satisfechas.
                horario.preferencias++;
            }
        }
        // Calcular la cantidad total de bloques libres entre clases
        // del horario definitivo.
        horario.bloquesLibres = Horario.contarLibres(horario.ocupados);
        // Calcular la puntuación final:
        // preferencias satisfechas menos bloques libres entre clases.
        // Esta puntuación se muestra en todos los niveles,
        // pero únicamente se utiliza como objetivo en el nivel 3.
        horario.puntuacion = horario.preferencias - horario.bloquesLibres;
        // Retornar el horario completo con sus grupos y estadísticas.
        return horario;
    }
}