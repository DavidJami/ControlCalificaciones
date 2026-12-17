package com.example.controlcalificaciones;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView txtPromedioApp;
    private TextView txtEstadoBadgeApp;
    private TextView txtAprobadasApp;
    private TextView txtEnCursoApp;
    private TextView txtReprobadasApp;
    private TextView txtTituloMaterias;

    private MaterialButton btnAgregarMateria;
    private MaterialButton btnLimpiar;
    private MaterialCardView cardEstadoVacio;
    private LinearLayout containerMaterias;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        // Iconos oscuros en la barra de estado sobre fondo claro
        WindowInsetsControllerCompat insetsController =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        insetsController.setAppearanceLightStatusBars(true);
        insetsController.setAppearanceLightNavigationBars(true);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Mapeo de vistas
        txtPromedioApp = findViewById(R.id.txtPromedioApp);
        txtEstadoBadgeApp = findViewById(R.id.txtEstadoBadgeApp);
        txtAprobadasApp = findViewById(R.id.txtAprobadasApp);
        txtEnCursoApp = findViewById(R.id.txtEnCursoApp);
        txtReprobadasApp = findViewById(R.id.txtReprobadasApp);
        txtTituloMaterias = findViewById(R.id.txtTituloMaterias);

        btnAgregarMateria = findViewById(R.id.btnAgregarMateria);
        btnLimpiar = findViewById(R.id.btnLimpiar);
        cardEstadoVacio = findViewById(R.id.cardEstadoVacio);
        containerMaterias = findViewById(R.id.containerMaterias);

        btnAgregarMateria.setOnClickListener(v -> mostrarDialogoMateria(-1, null));
        btnLimpiar.setOnClickListener(v -> confirmarLimpieza());

        actualizarInterfaz();
    }

    private void mostrarDialogoMateria(int indiceEditar, CalificacionesStorage.Materia materiaExistente) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_materia, null);

        TextInputLayout tilMateria = view.findViewById(R.id.tilDialogMateria);
        TextInputEditText etMateria = view.findViewById(R.id.etDialogMateria);
        TextInputEditText etP1 = view.findViewById(R.id.etDialogP1);
        TextInputEditText etP2 = view.findViewById(R.id.etDialogP2);
        TextInputEditText etP3 = view.findViewById(R.id.etDialogP3);
        TextView txtError = view.findViewById(R.id.txtDialogError);

        boolean esEdicion = (materiaExistente != null && indiceEditar >= 0);

        if (esEdicion) {
            etMateria.setText(materiaExistente.nombre);
            if (materiaExistente.p1 != null) etP1.setText(formatearInputNota(materiaExistente.p1));
            if (materiaExistente.p2 != null) etP2.setText(formatearInputNota(materiaExistente.p2));
            if (materiaExistente.p3 != null) etP3.setText(formatearInputNota(materiaExistente.p3));
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(esEdicion ? "Editar materia y parciales" : "Nueva materia")
                .setView(view)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton(esEdicion ? "Guardar cambios" : "Registrar", null)
                .create();

        dialog.setOnShowListener(d -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                tilMateria.setError(null);
                txtError.setVisibility(View.GONE);

                String nombre = etMateria.getText() != null ? etMateria.getText().toString().trim() : "";
                if (nombre.isEmpty()) {
                    tilMateria.setError("Escribe el nombre de la materia");
                    return;
                }

                Double p1, p2, p3;
                try {
                    p1 = parsearParcial(etP1, "Parcial 1");
                    p2 = parsearParcial(etP2, "Parcial 2");
                    p3 = parsearParcial(etP3, "Parcial 3");
                } catch (IllegalArgumentException ex) {
                    txtError.setText(ex.getMessage());
                    txtError.setVisibility(View.VISIBLE);
                    return;
                }

                if (esEdicion) {
                    CalificacionesStorage.actualizarMateria(this, indiceEditar, nombre, p1, p2, p3);
                    Toast.makeText(this, "Notas actualizadas", Toast.LENGTH_SHORT).show();
                } else {
                    CalificacionesStorage.agregarMateria(this, nombre, p1, p2, p3);
                    Toast.makeText(this, "Materia registrada", Toast.LENGTH_SHORT).show();
                }

                actualizarInterfaz();
                CalificacionesWidget.actualizarTodosLosWidgets(this);
                dialog.dismiss();
            });
        });

        dialog.show();
    }

    private Double parsearParcial(TextInputEditText campo, String etiqueta) {
        String texto = campo.getText() != null ? campo.getText().toString().trim().replace(',', '.') : "";
        if (texto.isEmpty()) {
            return null;
        }
        double valor;
        try {
            valor = Double.parseDouble(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(etiqueta + ": ingresa un número válido.");
        }
        if (valor < CalificacionesStorage.NOTA_MINIMA || valor > CalificacionesStorage.NOTA_MAXIMA) {
            throw new IllegalArgumentException(etiqueta + ": la nota debe estar entre 0 y 20.");
        }
        return valor;
    }

    private String formatearInputNota(double nota) {
        if (nota == Math.floor(nota)) {
            return String.format(Locale.US, "%.0f", nota);
        }
        return String.format(Locale.US, "%.2f", nota);
    }

    private void confirmarLimpieza() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Limpiar todas las materias")
                .setMessage("¿Deseas eliminar todas las materias y parciales registrados? El promedio volverá a 0.00.")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Limpiar todo", (dialog, which) -> {
                    CalificacionesStorage.limpiarTodo(this);
                    actualizarInterfaz();
                    CalificacionesWidget.actualizarTodosLosWidgets(this);
                    Toast.makeText(this, "Registros eliminados", Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void actualizarInterfaz() {
        List<CalificacionesStorage.Materia> materias = CalificacionesStorage.obtenerMaterias(this);
        int totalMaterias = materias.size();
        double promedioGeneral = CalificacionesStorage.obtenerPromedioGeneral(this);
        String estadoGeneral = CalificacionesStorage.obtenerEstadoGeneral(this);

        // Tarjeta Hero
        txtPromedioApp.setText(String.format(Locale.US, "%.2f", promedioGeneral));
        txtEstadoBadgeApp.setText(estadoGeneral);
        txtAprobadasApp.setText(String.valueOf(CalificacionesStorage.obtenerCantidadAprobadas(this)));
        txtEnCursoApp.setText(String.valueOf(CalificacionesStorage.obtenerCantidadEnCurso(this)));
        txtReprobadasApp.setText(String.valueOf(CalificacionesStorage.obtenerCantidadReprobadas(this)));

        if ("Aprobado".equals(estadoGeneral)) {
            txtEstadoBadgeApp.setBackgroundResource(R.drawable.pill_bg_pass);
            txtEstadoBadgeApp.setTextColor(Color.parseColor("#86EFAC"));
        } else if ("En riesgo".equals(estadoGeneral)) {
            txtEstadoBadgeApp.setBackgroundResource(R.drawable.pill_bg_warning);
            txtEstadoBadgeApp.setTextColor(Color.parseColor("#FDE68A"));
        } else if ("Reprobado".equals(estadoGeneral)) {
            txtEstadoBadgeApp.setBackgroundResource(R.drawable.pill_bg_fail);
            txtEstadoBadgeApp.setTextColor(Color.parseColor("#FECACA"));
        } else {
            txtEstadoBadgeApp.setBackgroundResource(R.drawable.pill_bg_neutral);
            txtEstadoBadgeApp.setTextColor(Color.parseColor("#E2E8F0"));
        }

        txtTituloMaterias.setText(totalMaterias == 0 ? "Mis materias" : "Mis materias (" + totalMaterias + ")");

        // Lista dinámica de materias
        containerMaterias.removeAllViews();
        if (totalMaterias == 0) {
            cardEstadoVacio.setVisibility(View.VISIBLE);
            btnLimpiar.setVisibility(View.GONE);
            return;
        }

        cardEstadoVacio.setVisibility(View.GONE);
        btnLimpiar.setVisibility(View.VISIBLE);

        LayoutInflater inflater = LayoutInflater.from(this);
        for (int i = materias.size() - 1; i >= 0; i--) {
            final int indiceReal = i;
            final CalificacionesStorage.Materia materia = materias.get(i);

            View card = inflater.inflate(R.layout.item_materia, containerMaterias, false);
            TextView txtNombre = card.findViewById(R.id.txtMateriaNombre);
            TextView txtEstado = card.findViewById(R.id.txtMateriaEstado);
            TextView txtPromedio = card.findViewById(R.id.txtMateriaPromedio);
            TextView txtP1 = card.findViewById(R.id.txtP1);
            TextView txtP2 = card.findViewById(R.id.txtP2);
            TextView txtP3 = card.findViewById(R.id.txtP3);
            TextView txtProyeccion = card.findViewById(R.id.txtMateriaProyeccion);
            MaterialButton btnEditar = card.findViewById(R.id.btnEditarMateria);
            ImageButton btnEliminar = card.findViewById(R.id.btnEliminarMateria);

            txtNombre.setText(materia.nombre);
            txtEstado.setText(materia.getEstado());
            txtPromedio.setText(materia.getParcialesRegistrados() == 0
                    ? "—"
                    : String.format(Locale.US, "%.2f", materia.getPromedio()));

            asignarTextoParcial(txtP1, materia.p1);
            asignarTextoParcial(txtP2, materia.p2);
            asignarTextoParcial(txtP3, materia.p3);

            txtProyeccion.setText(materia.getMensajeProyeccion());

            if (materia.estaAprobada()) {
                txtEstado.setBackgroundResource(R.drawable.pill_light_pass);
                txtEstado.setTextColor(ContextCompat.getColor(this, R.color.status_pass_text));
                txtPromedio.setTextColor(ContextCompat.getColor(this, R.color.status_pass_text));
            } else if (materia.estaReprobada()) {
                txtEstado.setBackgroundResource(R.drawable.pill_light_fail);
                txtEstado.setTextColor(ContextCompat.getColor(this, R.color.status_fail_text));
                txtPromedio.setTextColor(ContextCompat.getColor(this, R.color.status_fail_text));
            } else if (materia.getParcialesRegistrados() > 0) {
                txtEstado.setBackgroundResource(R.drawable.pill_light_progress);
                txtEstado.setTextColor(ContextCompat.getColor(this, R.color.brand_primary));
                txtPromedio.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
            } else {
                txtEstado.setBackgroundResource(R.drawable.pill_light_neutral);
                txtEstado.setTextColor(ContextCompat.getColor(this, R.color.status_empty_text));
                txtPromedio.setTextColor(ContextCompat.getColor(this, R.color.text_muted));
            }

            btnEditar.setOnClickListener(v -> mostrarDialogoMateria(indiceReal, materia));

            btnEliminar.setOnClickListener(v -> {
                CalificacionesStorage.eliminarMateria(this, indiceReal);
                actualizarInterfaz();
                CalificacionesWidget.actualizarTodosLosWidgets(this);
                Toast.makeText(this, "Materia eliminada", Toast.LENGTH_SHORT).show();
            });

            containerMaterias.addView(card);
        }
    }

    private void asignarTextoParcial(TextView tv, Double nota) {
        if (nota == null) {
            tv.setText("—");
            tv.setTextColor(ContextCompat.getColor(this, R.color.text_muted));
        } else {
            tv.setText(String.format(Locale.US, "%.1f", nota));
            int colorRes = (nota >= CalificacionesStorage.NOTA_APROBATORIA)
                    ? R.color.status_pass_text
                    : R.color.status_fail_text;
            tv.setTextColor(ContextCompat.getColor(this, colorRes));
        }
    }
}
