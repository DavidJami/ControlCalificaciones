package com.example.controlcalificaciones;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.widget.RemoteViews;

import java.util.List;
import java.util.Locale;

public class CalificacionesWidget extends AppWidgetProvider {

    public static final String ACTION_ACTUALIZAR = "com.example.controlcalificaciones.ACTION_ACTUALIZAR";

    static void updateAppWidget(Context context, AppWidgetManager appWidgetManager, int appWidgetId) {
        // 1. Leer los datos guardados en SharedPreferences
        List<CalificacionesStorage.Materia> materias = CalificacionesStorage.obtenerMaterias(context);
        int totalMaterias = materias.size();
        int aprobadas = CalificacionesStorage.obtenerCantidadAprobadas(context);
        double promedio = CalificacionesStorage.obtenerPromedioGeneral(context);
        String estado = CalificacionesStorage.obtenerEstadoGeneral(context);
        String ultimaMateria = CalificacionesStorage.obtenerResumenUltimaMateria(context);

        // 2. Construir RemoteViews con el diseño del widget (sin barra de progreso)
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.calificaciones_widget);

        views.setTextViewText(R.id.txtPromedioWidget, String.format(Locale.US, "%.2f", promedio));
        views.setTextViewText(R.id.txtEstadoWidget, estado);
        views.setTextViewText(R.id.txtDetalleWidget, ultimaMateria);

        if (totalMaterias == 0) {
            views.setTextViewText(R.id.txtResumenWidget, "0 materias");
        } else {
            String etqMaterias = (totalMaterias == 1) ? "1 materia" : totalMaterias + " materias";
            views.setTextViewText(R.id.txtResumenWidget, etqMaterias + " • " + aprobadas + " aprob.");
        }

        // Color e insignia según el estado general
        if ("Aprobado".equals(estado)) {
            views.setTextColor(R.id.txtEstadoWidget, Color.parseColor("#86EFAC"));
            views.setInt(R.id.txtEstadoWidget, "setBackgroundResource", R.drawable.pill_bg_pass);
        } else if ("En riesgo".equals(estado)) {
            views.setTextColor(R.id.txtEstadoWidget, Color.parseColor("#FDE68A"));
            views.setInt(R.id.txtEstadoWidget, "setBackgroundResource", R.drawable.pill_bg_warning);
        } else if ("Reprobado".equals(estado)) {
            views.setTextColor(R.id.txtEstadoWidget, Color.parseColor("#FECACA"));
            views.setInt(R.id.txtEstadoWidget, "setBackgroundResource", R.drawable.pill_bg_fail);
        } else {
            views.setTextColor(R.id.txtEstadoWidget, Color.parseColor("#E2E8F0"));
            views.setInt(R.id.txtEstadoWidget, "setBackgroundResource", R.drawable.pill_bg_neutral);
        }

        // 3. PendingIntent para abrir la aplicación al tocar "+ Registrar notas"
        Intent intentAbrir = new Intent(context, MainActivity.class);
        PendingIntent pendingIntentAbrir = PendingIntent.getActivity(
                context,
                appWidgetId,
                intentAbrir,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        views.setOnClickPendingIntent(R.id.btnAbrirWidget, pendingIntentAbrir);

        // 4. PendingIntent para refrescar el widget desde la pantalla de inicio
        Intent intentRefrescar = new Intent(context, CalificacionesWidget.class);
        intentRefrescar.setAction(ACTION_ACTUALIZAR);
        PendingIntent pendingIntentRefrescar = PendingIntent.getBroadcast(
                context,
                appWidgetId + 1000,
                intentRefrescar,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        views.setOnClickPendingIntent(R.id.btnRefrescarWidget, pendingIntentRefrescar);

        // 5. Actualizar mediante AppWidgetManager
        appWidgetManager.updateAppWidget(appWidgetId, views);
    }

    public static void actualizarTodosLosWidgets(Context context) {
        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
        ComponentName esteWidget = new ComponentName(context, CalificacionesWidget.class);
        int[] appWidgetIds = appWidgetManager.getAppWidgetIds(esteWidget);

        for (int appWidgetId : appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId);
        }
    }

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int appWidgetId : appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId);
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (ACTION_ACTUALIZAR.equals(intent.getAction())) {
            actualizarTodosLosWidgets(context);
        }
    }
}
