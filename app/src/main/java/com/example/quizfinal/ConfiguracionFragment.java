package com.example.quizfinal.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.quizfinal.LoginActivity;
import com.example.quizfinal.R;
import com.example.quizfinal.utils.SessionManager;

public class ConfiguracionFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_configuracion, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        SessionManager session = new SessionManager(requireContext());

        String nombre = session.getNombre();

        // Avatar: primera letra del nombre
        TextView tvAvatar = view.findViewById(R.id.tvAvatar);
        tvAvatar.setText(nombre.isEmpty() ? "?" : nombre.substring(0, 1).toUpperCase());

        ((TextView) view.findViewById(R.id.tvNombreCabecera)).setText(nombre);
        ((TextView) view.findViewById(R.id.tvNombre)).setText(nombre);
        ((TextView) view.findViewById(R.id.tvCorreo)).setText(session.getCorreo());
        ((TextView) view.findViewById(R.id.tvFecha)).setText(session.getFechaNacimiento());

        // Cerrar sesión: borra SharedPreferences y manda al login
        view.findViewById(R.id.btnCerrarSesion).setOnClickListener(v -> {
            session.cerrarSesion();

            Intent intent = new Intent(requireContext(), LoginActivity.class);
            // Borra el historial de pantallas para que "atrás" no regrese al menú
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}