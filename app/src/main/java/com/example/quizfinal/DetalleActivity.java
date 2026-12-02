package com.example.quizfinal;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.quizfinal.model.Pelicula;

public class DetalleActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle);

        // Recibimos la película que mandó el Home
        Pelicula p = (Pelicula) getIntent().getSerializableExtra("pelicula");
        if (p == null) {
            finish();
            return;
        }

        ImageView ivBanner = findViewById(R.id.ivBanner);
        ImageView ivPoster = findViewById(R.id.ivPoster);

        Glide.with(this).load(p.getMovieBanner())
                .placeholder(R.drawable.bg_placeholder).into(ivBanner);
        Glide.with(this).load(p.getImage())
                .placeholder(R.drawable.bg_placeholder).into(ivPoster);

        ((TextView) findViewById(R.id.tvTitulo)).setText(p.getTitle());
        ((TextView) findViewById(R.id.tvTituloOriginal)).setText(p.getOriginalTitle());
        ((TextView) findViewById(R.id.tvAnio)).setText("📅 " + p.getReleaseDate());
        ((TextView) findViewById(R.id.tvDuracion)).setText("⏱ " + p.getRunningTime() + " min");
        ((TextView) findViewById(R.id.tvPuntaje)).setText("★ " + p.getRtScore() + "/100");
        ((TextView) findViewById(R.id.tvDescripcion)).setText(p.getDescription());
        ((TextView) findViewById(R.id.tvDirector)).setText(p.getDirector());
        ((TextView) findViewById(R.id.tvProductor)).setText(p.getProducer());

        findViewById(R.id.btnVolver).setOnClickListener(v -> finish());
    }
}