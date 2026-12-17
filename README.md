# Control de Calificaciones (App Widget en Android)

Aplicación móvil nativa en Android (**Java** y **XML**) con **App Widget** para la pantalla de inicio, desarrollada para el **Informe 2.2 (Caso 5: Control de calificaciones)** de la asignatura *Desarrollo de Aplicaciones Móviles* (ESPE).

## Funcionalidades
- Registro, edición y eliminación de materias con **3 parciales** (`P1`, `P2`, `P3`) en escala de **0 a 20** (nota mínima para aprobar: **14/20**, equivalente a 42/60 puntos).
- Cálculo automático del promedio por materia, estado (**Aprobado**, **En curso**, **Reprobado**) y nota necesaria en los parciales faltantes.
- Cálculo del **promedio general** del semestre y conteo de materias aprobadas, en curso y reprobadas.
- Persistencia local con `SharedPreferences` (JSON).
- **App Widget** interactivo en la pantalla de inicio con `AppWidgetProvider`, `RemoteViews`, `PendingIntent` y `AppWidgetManager`, con actualización automática y botones directos para registrar notas o refrescar.

## Tecnologías
- Java (JDK 11) y Android SDK (`minSdk = 24`)
- XML y Material Components (Material 3)
- `SharedPreferences`, `AppWidgetProvider`, `RemoteViews`, `PendingIntent`, `AppWidgetManager`

## Integrantes
- Lucas Góngora
- Klever Jami
- Juda Grijalva
