package com.example.quizfinal.network;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    private static final String BACKEND_URL = "https://TU_ID.mockapi.io/api/v1/";
    private static final String PELICULAS_URL = "https://ghibliapi.vercel.app/";

    private static BackendApi backendApi;
    private static PeliculasApi peliculasApi;

    public static BackendApi getBackendApi() {
        if (backendApi == null) {
            backendApi = crear(BACKEND_URL).create(BackendApi.class);
        }
        return backendApi;
    }

    public static PeliculasApi getPeliculasApi() {
        if (peliculasApi == null) {
            peliculasApi = crear(PELICULAS_URL).create(PeliculasApi.class);
        }
        return peliculasApi;
    }

    private static Retrofit crear(String baseUrl) {
        return new Retrofit.Builder()
                .baseUrl(baseUrl)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
    }
}