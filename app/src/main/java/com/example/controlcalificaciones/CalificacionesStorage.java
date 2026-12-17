package com.example.controlcalificaciones;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CalificacionesStorage {

    private static final String PREFS_NAME = "CalificacionesPrefs";
    private static final String KEY_MATERIAS = "lista_materias";

    public static final double NOTA_MINIMA = 0.0;
    public static final double NOTA_MAXIMA = 20.0;
    public static final double NOTA_APROBATORIA = 14.0;
    public static final int TOTAL_PARCIALES = 3;
    public static final double PUNTOS_PARA_APROBAR = NOTA_APROBATORIA * TOTAL_PARCIALES; // 42.0 / 60

    public static class Materia {
        public final String nombre;
        public final Double p1;
        public final Double p2;
        public final Double p3;

        public Materia(String nombre, Double p1, Double p2, Double p3) {
            this.nombre = nombre;
            this.p1 = p1;
            this.p2 = p2;
            this.p3 = p3;
        }

        public int getParcialesRegistrados() {
            int count = 0;
            if (p1 != null) count++;
            if (p2 != null) count++;
            if (p3 != null) count++;
            return count;
        }

        public double getSuma() {
            double suma = 0.0;
            if (p1 != null) suma += p1;
            if (p2 != null) suma += p2;
            if (p3 != null) suma += p3;
            return suma;
        }

        public double getPromedio() {
            int registrados = getParcialesRegistrados();
            if (registrados == 0) {
                return 0.0;
            }
            return getSuma() / registrados;
        }

        public boolean estaFinalizada() {
            return getParcialesRegistrados() == TOTAL_PARCIALES;
        }

        public boolean estaAprobada() {
            return estaFinalizada() && getPromedio() >= NOTA_APROBATORIA;
        }

        public boolean estaReprobada() {
            return estaFinalizada() && getPromedio() < NOTA_APROBATORIA;
        }

        public String getEstado() {
            int registrados = getParcialesRegistrados();
            if (registrados == 0) {
                return "Sin notas";
            }
            if (registrados < TOTAL_PARCIALES) {
                return "En curso (" + registrados + "/3)";
            }
            return getPromedio() >= NOTA_APROBATORIA ? "Aprobado" : "Reprobado";
        }

        public String getMensajeProyeccion() {
            int registrados = getParcialesRegistrados();
            double suma = getSuma();

            if (registrados == 0) {
                return "Registra el Parcial 1 para iniciar el seguimiento.";
            }

            if (registrados == TOTAL_PARCIALES) {
                if (getPromedio() >= NOTA_APROBATORIA) {
                    return String.format(Locale.US, "Semestre finalizado • Acumulado: %.2f / 60 pts", suma);
                } else {
                    return String.format(Locale.US, "Semestre finalizado • Acumulado: %.2f / 60 pts (mín. 42)", suma);
                }
            }

            int faltantes = TOTAL_PARCIALES - registrados;
            double puntosFaltantes = PUNTOS_PARA_APROBAR - suma;

            if (puntosFaltantes <= 0.0) {
                return String.format(Locale.US, "Aprobado asegurado • Llevas %.2f / 60 pts", suma);
            }

            double notaNecesaria = puntosFaltantes / faltantes;
            if (notaNecesaria > NOTA_MAXIMA) {
                return String.format(Locale.US, "No alcanza el mínimo (requiere %.2f por parcial)", notaNecesaria);
            }

            if (faltantes == 1) {
                return String.format(Locale.US, "Necesitas %.2f en el parcial restante para aprobar", notaNecesaria);
            } else {
                return String.format(Locale.US, "Necesitas %.2f en cada parcial restante para aprobar", notaNecesaria);
            }
        }
    }

    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static List<Materia> obtenerMaterias(Context context) {
        List<Materia> lista = new ArrayList<>();
        String json = getPrefs(context).getString(KEY_MATERIAS, "[]");
        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                String nombre = obj.optString("nombre", "Materia #" + (i + 1));
                Double p1 = obj.isNull("p1") ? null : obj.optDouble("p1");
                Double p2 = obj.isNull("p2") ? null : obj.optDouble("p2");
                Double p3 = obj.isNull("p3") ? null : obj.optDouble("p3");
                lista.add(new Materia(nombre, p1, p2, p3));
            }
        } catch (JSONException ignored) {
        }
        return lista;
    }

    private static void guardarMaterias(Context context, List<Materia> lista) {
        JSONArray array = new JSONArray();
        for (Materia m : lista) {
            JSONObject obj = new JSONObject();
            try {
                obj.put("nombre", m.nombre);
                obj.put("p1", m.p1 != null ? m.p1 : JSONObject.NULL);
                obj.put("p2", m.p2 != null ? m.p2 : JSONObject.NULL);
                obj.put("p3", m.p3 != null ? m.p3 : JSONObject.NULL);
                array.put(obj);
            } catch (JSONException ignored) {
            }
        }
        getPrefs(context).edit().putString(KEY_MATERIAS, array.toString()).apply();
    }

    public static void agregarMateria(Context context, String nombre, Double p1, Double p2, Double p3) {
        List<Materia> lista = obtenerMaterias(context);
        lista.add(new Materia(nombre.trim(), p1, p2, p3));
        guardarMaterias(context, lista);
    }

    public static void actualizarMateria(Context context, int indice, String nombre, Double p1, Double p2, Double p3) {
        List<Materia> lista = obtenerMaterias(context);
        if (indice >= 0 && indice < lista.size()) {
            lista.set(indice, new Materia(nombre.trim(), p1, p2, p3));
            guardarMaterias(context, lista);
        }
    }

    public static void eliminarMateria(Context context, int indice) {
        List<Materia> lista = obtenerMaterias(context);
        if (indice >= 0 && indice < lista.size()) {
            lista.remove(indice);
            guardarMaterias(context, lista);
        }
    }

    public static void limpiarTodo(Context context) {
        getPrefs(context).edit().clear().apply();
    }

    public static double obtenerPromedioGeneral(Context context) {
        List<Materia> lista = obtenerMaterias(context);
        double sumaPromedios = 0.0;
        int materiasConNotas = 0;

        for (Materia m : lista) {
            if (m.getParcialesRegistrados() > 0) {
                sumaPromedios += m.getPromedio();
                materiasConNotas++;
            }
        }

        if (materiasConNotas == 0) {
            return 0.0;
        }
        return sumaPromedios / materiasConNotas;
    }

    public static int obtenerCantidadConNotas(Context context) {
        int count = 0;
        for (Materia m : obtenerMaterias(context)) {
            if (m.getParcialesRegistrados() > 0) count++;
        }
        return count;
    }

    public static int obtenerCantidadAprobadas(Context context) {
        int count = 0;
        for (Materia m : obtenerMaterias(context)) {
            if (m.estaAprobada()) count++;
        }
        return count;
    }

    public static int obtenerCantidadReprobadas(Context context) {
        int count = 0;
        for (Materia m : obtenerMaterias(context)) {
            if (m.estaReprobada()) count++;
        }
        return count;
    }

    public static int obtenerCantidadEnCurso(Context context) {
        int count = 0;
        for (Materia m : obtenerMaterias(context)) {
            if (!m.estaFinalizada()) count++;
        }
        return count;
    }

    public static String obtenerEstadoGeneral(Context context) {
        if (obtenerCantidadConNotas(context) == 0) {
            return "Sin notas";
        }
        double promedio = obtenerPromedioGeneral(context);
        if (promedio >= NOTA_APROBATORIA) {
            return "Aprobado";
        }
        return obtenerCantidadEnCurso(context) > 0 ? "En riesgo" : "Reprobado";
    }

    public static String obtenerResumenUltimaMateria(Context context) {
        List<Materia> lista = obtenerMaterias(context);
        if (lista.isEmpty()) {
            return "Agrega tus materias y 3 parciales";
        }
        Materia ultima = lista.get(lista.size() - 1);
        int reg = ultima.getParcialesRegistrados();
        if (reg == 0) {
            return ultima.nombre + ": sin parciales aún";
        }
        return String.format(Locale.US, "%s: %.2f (%d/3 parciales)", ultima.nombre, ultima.getPromedio(), reg);
    }
}
