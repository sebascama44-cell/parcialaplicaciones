package com.example.quizfinal.network;

import com.example.quizfinal.model.Pelicula;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;

public interface PeliculasApi {

    @GET("films")
    Call<List<Pelicula>> obtenerPeliculas();
}