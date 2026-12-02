package com.example.quizfinal;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quizfinal.model.Usuario;
import com.example.quizfinal.network.RetrofitClient;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout tilNombre, tilCorreo, tilPassword, tilFecha;
    private TextInputEditText etNombre, etCorreo, etPassword, etFecha;
    private MaterialButton btnRegistrar;
    private ProgressBar progress;
    private TextView tvError;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        tilNombre = findViewById(R.id.tilNombre);
        tilCorreo = findViewById(R.id.tilCorreo);
        tilPassword = findViewById(R.id.tilPassword);
        tilFecha = findViewById(R.id.tilFecha);
        etNombre = findViewById(R.id.etNombre);
        etCorreo = findViewById(R.id.etCorreo);
        etPassword = findViewById(R.id.etPassword);
        etFecha = findViewById(R.id.etFecha);
        btnRegistrar = findViewById(R.id.btnRegistrar);
        progress = findViewById(R.id.progress);
        tvError = findViewById(R.id.tvError);

        etFecha.setOnClickListener(v -> mostrarCalendario());
        btnRegistrar.setOnClickListener(v -> intentarRegistro());
        findViewById(R.id.tvVolver).setOnClickListener(v -> finish());
    }

    private void mostrarCalendario() {
        Calendar c = Calendar.getInstance();
        DatePickerDialog dialogo = new DatePickerDialog(this,
                (view, year, month, day) -> {
                    // month empieza en 0 (enero = 0), por eso sumamos 1
                    String fecha = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day);
                    etFecha.setText(fecha);
                    tilFecha.setError(null);
                },
                c.get(Calendar.YEAR) - 18, c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));

        // No se puede elegir una fecha futura
        dialogo.getDatePicker().setMaxDate(System.currentTimeMillis());
        dialogo.show();
    }

    private void intentarRegistro() {
        String nombre = etNombre.getText().toString().trim();
        String correo = etCorreo.getText().toString().trim();
        String password = etPassword.getText().toString();
        String fecha = etFecha.getText().toString().trim();

        if (!validarCampos(nombre, correo, password, fecha)) return;

        mostrarCargando(true);

        // Paso 1: revisar que el correo no exista ya
        RetrofitClient.getBackendApi().buscarPorCorreo(correo).enqueue(new Callback<List<Usuario>>() {
            @Override
            public void onResponse(Call<List<Usuario>> call, Response<List<Usuario>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    for (Usuario u : response.body()) {
                        if (u.getCorreo().equalsIgnoreCase(correo)) {
                            mostrarCargando(false);
                            mostrarError("Ese correo ya está registrado");
                            return;
                        }
                    }
                }
                // 404 (nadie con ese correo) o sin coincidencia exacta: se puede registrar
                guardarUsuarioNuevo(new Usuario(nombre, correo.toLowerCase(), password, fecha));
            }

            @Override
            public void onFailure(Call<List<Usuario>> call, Throwable t) {
                mostrarCargando(false);
                mostrarError("No se pudo conectar. Revisa tu internet.");
            }
        });
    }

    // Paso 2: guardar el usuario en el servicio
    private void guardarUsuarioNuevo(Usuario nuevo) {
        RetrofitClient.getBackendApi().crearUsuario(nuevo).enqueue(new Callback<Usuario>() {
            @Override
            public void onResponse(Call<Usuario> call, Response<Usuario> response) {
                mostrarCargando(false);
                if (response.isSuccessful()) {
                    Toast.makeText(RegisterActivity.this,
                            "¡Cuenta creada! Ya puedes iniciar sesión", Toast.LENGTH_LONG).show();
                    finish(); // vuelve al login
                } else {
                    mostrarError("No se pudo registrar (" + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<Usuario> call, Throwable t) {
                mostrarCargando(false);
                mostrarError("No se pudo conectar. Revisa tu internet.");
            }
        });
    }

    private boolean validarCampos(String nombre, String correo, String password, String fecha) {
        boolean valido = true;
        tilNombre.setError(null);
        tilCorreo.setError(null);
        tilPassword.setError(null);
        tilFecha.setError(null);
        tvError.setVisibility(View.GONE);

        // Nombre: no vacío, solo letras y espacios
        if (nombre.isEmpty()) {
            tilNombre.setError("Ingresa tu nombre");
            valido = false;
        } else if (!nombre.matches("^[\\p{L} ]{2,50}$")) {
            tilNombre.setError("Solo letras y espacios (mínimo 2)");
            valido = false;
        }

        // Correo: no vacío y con formato de email
        if (correo.isEmpty()) {
            tilCorreo.setError("Ingresa tu correo");
            valido = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            tilCorreo.setError("El correo no tiene un formato válido");
            valido = false;
        }

        // Contraseña: no vacía y mínimo 6 caracteres
        if (password.isEmpty()) {
            tilPassword.setError("Ingresa una contraseña");
            valido = false;
        } else if (password.length() < 6) {
            tilPassword.setError("Mínimo 6 caracteres");
            valido = false;
        }

        // Fecha: no vacía, formato yyyy-MM-dd real y no futura
        if (fecha.isEmpty()) {
            tilFecha.setError("Selecciona tu fecha de nacimiento");
            valido = false;
        } else {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            sdf.setLenient(false);
            try {
                Date d = sdf.parse(fecha);
                if (d == null || d.after(new Date())) {
                    tilFecha.setError("La fecha no puede ser futura");
                    valido = false;
                }
            } catch (ParseException e) {
                tilFecha.setError("Fecha no válida");
                valido = false;
            }
        }
        return valido;
    }

    private void mostrarError(String mensaje) {
        tvError.setText(mensaje);
        tvError.setVisibility(View.VISIBLE);
    }

    private void mostrarCargando(boolean cargando) {
        progress.setVisibility(cargando ? View.VISIBLE : View.GONE);
        btnRegistrar.setEnabled(!cargando);
    }
}