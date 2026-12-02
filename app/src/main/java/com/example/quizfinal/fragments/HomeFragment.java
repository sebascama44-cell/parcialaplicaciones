package com.example.quizfinal.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quizfinal.DetalleActivity;
import com.example.quizfinal.R;
import com.example.quizfinal.adapter.PeliculaAdapter;
import com.example.quizfinal.model.Pelicula;
import com.example.quizfinal.network.RetrofitClient;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment {

    private PeliculaAdapter adapter;
    private ProgressBar progress;
    private TextView tvVacio;
    private TextInputEditText etBuscar;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView rv = view.findViewById(R.id.rvPeliculas);
        progress = view.findViewById(R.id.progress);
        tvVacio = view.findViewById(R.id.tvVacio);
        etBuscar = view.findViewById(R.id.etBuscar);

        // Adaptador con listener: al tocar una película abrimos el detalle (punto 6)
        adapter = new PeliculaAdapter(pelicula -> {
            Intent intent = new Intent(requireContext(), DetalleActivity.class);
            intent.putExtra("pelicula", pelicula);
            startActivity(intent);
        });

        rv.setLayoutManager(new GridLayoutManager(requireContext(), 2)); // 2 columnas
        rv.setAdapter(adapter);

        // Filtro: cada vez que se escribe una letra, se filtra la lista
        etBuscar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filtrar(s.toString());
                actualizarVacio();
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        cargarPeliculas();
    }

    private void cargarPeliculas() {
        progress.setVisibility(View.VISIBLE);

        RetrofitClient.getPeliculasApi().obtenerPeliculas().enqueue(new Callback<List<Pelicula>>() {
            @Override
            public void onResponse(Call<List<Pelicula>> call, Response<List<Pelicula>> response) {
                if (!isAdded()) return; // el fragment ya no está en pantalla
                progress.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    adapter.setPeliculas(response.body());
                    adapter.filtrar(etBuscar.getText().toString());
                    actualizarVacio();
                } else {
                    Toast.makeText(requireContext(),
                            "Error al cargar películas (" + response.code() + ")",
                            Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<List<Pelicula>> call, Throwable t) {
                if (!isAdded()) return;
                progress.setVisibility(View.GONE);
                Toast.makeText(requireContext(),
                        "No se pudo conectar. Revisa tu internet.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void actualizarVacio() {
        tvVacio.setVisibility(adapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
    }
}