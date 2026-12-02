package com.example.quizfinal.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.quizfinal.R;
import com.example.quizfinal.model.Pelicula;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PeliculaAdapter extends RecyclerView.Adapter<PeliculaAdapter.ViewHolder> {

    // Listener: avisa al fragment cuando tocan una película
    public interface OnPeliculaClickListener {
        void onPeliculaClick(Pelicula pelicula);
    }

    private final List<Pelicula> todas = new ArrayList<>();     // lista completa
    private final List<Pelicula> visibles = new ArrayList<>();  // lista filtrada que se pinta
    private final OnPeliculaClickListener listener;

    public PeliculaAdapter(OnPeliculaClickListener listener) {
        this.listener = listener;
    }

    public void setPeliculas(List<Pelicula> lista) {
        todas.clear();
        todas.addAll(lista);
        visibles.clear();
        visibles.addAll(lista);
        notifyDataSetChanged();
    }

    // Filtro por título, título original o director
    public void filtrar(String texto) {
        String q = texto.trim().toLowerCase(Locale.getDefault());
        visibles.clear();
        if (q.isEmpty()) {
            visibles.addAll(todas);
        } else {
            for (Pelicula p : todas) {
                if (contiene(p.getTitle(), q)
                        || contiene(p.getOriginalTitle(), q)
                        || contiene(p.getDirector(), q)) {
                    visibles.add(p);
                }
            }
        }
        notifyDataSetChanged();
    }

    private boolean contiene(String campo, String q) {
        return campo != null && campo.toLowerCase(Locale.getDefault()).contains(q);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_pelicula, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Pelicula p = visibles.get(position);

        holder.tvTitulo.setText(p.getTitle());
        holder.tvAnio.setText(p.getReleaseDate() + "  •  " + p.getDirector());
        holder.tvPuntaje.setText("★ " + p.getRtScore());

        Glide.with(holder.itemView.getContext())
                .load(p.getImage())
                .placeholder(R.drawable.bg_placeholder)
                .into(holder.ivPoster);

        holder.itemView.setOnClickListener(v -> listener.onPeliculaClick(p));
    }

    @Override
    public int getItemCount() {
        return visibles.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPoster;
        TextView tvTitulo, tvAnio, tvPuntaje;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPoster = itemView.findViewById(R.id.ivPoster);
            tvTitulo = itemView.findViewById(R.id.tvTitulo);
            tvAnio = itemView.findViewById(R.id.tvAnio);
            tvPuntaje = itemView.findViewById(R.id.tvPuntaje);
        }
    }
}