package com.example.quizfinal.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.quizfinal.R;
import com.example.quizfinal.model.Pelicula;
import com.example.quizfinal.model.Solicitud;
import com.example.quizfinal.network.RetrofitClient;
import com.example.quizfinal.utils.SessionManager;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SolicitarFragment extends Fragment {

    private static final String PLACEHOLDER = "Selecciona una película";

    private Spinner spinner;
    private MaterialButton btnSolicitar;
    private ProgressBar progress;
    private TextView tvError;
    private ArrayAdapter<String> spinnerAdapter;
    private final List<String> titulos = new ArrayList<>();
    private SessionManager session;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_solicitar, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        session = new SessionManager(requireContext());
        spinner = view.findViewById(R.id.spinnerPeliculas);
        btnSolicitar = view.findViewById(R.id.btnSolicitar);
        progress = view.findViewById(R.id.progress);
        tvError = view.findViewById(R.id.tvError);

        // El spinner arranca solo con el texto "Selecciona una película"
        titulos.add(PLACEHOLDER);
        spinnerAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, titulos);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(spinnerAdapter);

        cargarPeliculasEnSpinner();

        btnSolicitar.setOnClickListener(v -> enviarSolicitud());
    }

    // Llena el spinner con los títulos que vienen de la API
    private void cargarPeliculasEnSpinner() {
        RetrofitClient.getPeliculasApi().obtenerPeliculas().enqueue(new Callback<List<Pelicula>>() {
            @Override
            public void onResponse(Call<List<Pelicula>> call, Response<List<Pelicula>> response) {
                if (!isAdded()) return;
                if (response.isSuccessful() && response.body() != null) {
                    titulos.clear();
                    titulos.add(PLACEHOLDER);
                    for (Pelicula p : response.body()) {
                        titulos.add(p.getTitle());
                    }
                    spinnerAdapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onFailure(Call<List<Pelicula>> call, Throwable t) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(),
                        "No se pudo cargar la lista. Revisa tu internet.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void enviarSolicitud() {
        tvError.setVisibility(View.GONE);

        // Validación: la posición 0 es el texto "Selecciona una película"
        if (spinner.getSelectedItemPosition() == 0) {
            tvError.setText("Debes seleccionar una película antes de solicitar");
            tvError.setVisibility(View.VISIBLE);
            Toast.makeText(requireContext(), "Selecciona una película", Toast.LENGTH_SHORT).show();
            return;
        }

        String pelicula = (String) spinner.getSelectedItem();
        Solicitud solicitud = new Solicitud(session.getId(), pelicula);

        progress.setVisibility(View.VISIBLE);
        btnSolicitar.setEnabled(false);

        RetrofitClient.getBackendApi().crearSolicitud(solicitud).enqueue(new Callback<Solicitud>() {
            @Override
            public void onResponse(Call<Solicitud> call, Response<Solicitud> response) {
                if (!isAdded()) return;
                progress.setVisibility(View.GONE);
                btnSolicitar.setEnabled(true);

                if (response.isSuccessful()) {
                    Toast.makeText(requireContext(),
                            "¡Solicitud enviada: " + pelicula + "!", Toast.LENGTH_LONG).show();
                    spinner.setSelection(0); // reiniciamos el spinner
                } else {
                    tvError.setText("No se pudo guardar la solicitud (" + response.code() + ")");
                    tvError.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Call<Solicitud> call, Throwable t) {
                if (!isAdded()) return;
                progress.setVisibility(View.GONE);
                btnSolicitar.setEnabled(true);
                tvError.setText("No se pudo conectar. Revisa tu internet.");
                tvError.setVisibility(View.VISIBLE);
            }
        });
    }
}