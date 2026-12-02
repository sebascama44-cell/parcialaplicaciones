package com.example.quizfinal.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.quizfinal.model.Usuario;

public class SessionManager {

    private static final String PREFS = "sesion_quizfinal";
    private static final String KEY_LOGUEADO = "logueado";
    private static final String KEY_ID = "id";
    private static final String KEY_NOMBRE = "nombre";
    private static final String KEY_CORREO = "correo";
    private static final String KEY_FECHA = "fecha_nacimiento";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public void guardarUsuario(Usuario u) {
        prefs.edit()
                .putBoolean(KEY_LOGUEADO, true)
                .putString(KEY_ID, u.getId())
                .putString(KEY_NOMBRE, u.getNombre())
                .putString(KEY_CORREO, u.getCorreo())
                .putString(KEY_FECHA, u.getFechaNacimiento())
                .apply();
    }

    public boolean estaLogueado() { return prefs.getBoolean(KEY_LOGUEADO, false); }
    public String getId() { return prefs.getString(KEY_ID, ""); }
    public String getNombre() { return prefs.getString(KEY_NOMBRE, ""); }
    public String getCorreo() { return prefs.getString(KEY_CORREO, ""); }
    public String getFechaNacimiento() { return prefs.getString(KEY_FECHA, ""); }

    public void cerrarSesion() {
        prefs.edit().clear().apply();
    }
}