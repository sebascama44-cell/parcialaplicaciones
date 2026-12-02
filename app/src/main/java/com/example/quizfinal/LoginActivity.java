package com.example.quizfinal;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quizfinal.model.Usuario;
import com.example.quizfinal.network.RetrofitClient;
import com.example.quizfinal.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private TextInputLayout tilCorreo, tilPassword;
    private TextInputEditText etCorreo, etPassword;
    private MaterialButton btnLogin;
    private ProgressBar progress;
    private TextView tvError;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        session = new SessionManager(this);

        // Si ya hay sesión guardada, saltamos directo al menú principal
        if (session.estaLogueado()) {
            irAlMenuPrincipal();
            return;
        }

        setContentView(R.layout.activity_login);

        tilCorreo = findViewById(R.id.tilCorreo);
        tilPassword = findViewById(R.id.tilPassword);
        etCorreo = findViewById(R.id.etCorreo);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        progress = findViewById(R.id.progress);
        tvError = findViewById(R.id.tvError);

        btnLogin.setOnClickListener(v -> intentarLogin());

        findViewById(R.id.tvIrRegistro).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void intentarLogin() {
        String correo = etCorreo.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (!validarCampos(correo, password)) return;

        mostrarCargando(true);

        RetrofitClient.getBackendApi().buscarPorCorreo(correo).enqueue(new Callback<List<Usuario>>() {
            @Override
            public void onResponse(Call<List<Usuario>> call, Response<List<Usuario>> response) {
                mostrarCargando(false);

                // 404 = MockAPI no encontró ningún usuario con ese correo
                if (response.code() == 404) {
                    mostrarError("Correo o contraseña incorrectos");
                    return;
                }
                if (!response.isSuccessful() || response.body() == null) {
                    mostrarError("Error del servidor (" + response.code() + ")");
                    return;
                }

                // Comparamos correo y contraseña exactos
                for (Usuario u : response.body()) {
                    if (u.getCorreo().equalsIgnoreCase(correo) && u.getPassword().equals(password)) {
                        session.guardarUsuario(u);
                        irAlMenuPrincipal();
                        return;
                    }
                }
                mostrarError("Correo o contraseña incorrectos");
            }

            @Override
            public void onFailure(Call<List<Usuario>> call, Throwable t) {
                mostrarCargando(false);
                mostrarError("No se pudo conectar. Revisa tu internet.");
            }
        });
    }

    private boolean validarCampos(String correo, String password) {
        boolean valido = true;
        tilCorreo.setError(null);
        tilPassword.setError(null);
        tvError.setVisibility(View.GONE);

        if (correo.isEmpty()) {
            tilCorreo.setError("Ingresa tu correo");
            valido = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            tilCorreo.setError("El correo no tiene un formato válido");
            valido = false;
        }

        if (password.isEmpty()) {
            tilPassword.setError("Ingresa tu contraseña");
            valido = false;
        }
        return valido;
    }

    private void mostrarError(String mensaje) {
        tvError.setText(mensaje);
        tvError.setVisibility(View.VISIBLE);
    }

    private void mostrarCargando(boolean cargando) {
        progress.setVisibility(cargando ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!cargando);
    }

    private void irAlMenuPrincipal() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}