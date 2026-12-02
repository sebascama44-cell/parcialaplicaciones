package com.example.quizfinal.network;

import com.example.quizfinal.model.Solicitud;
import com.example.quizfinal.model.Usuario;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface BackendApi {

    // Busca usuarios por correo (MockAPI responde 404 si no hay ninguno)
    @GET("usuarios")
    Call<List<Usuario>> buscarPorCorreo(@Query("correo") String correo);

    @POST("usuarios")
    Call<Usuario> crearUsuario(@Body Usuario usuario);

    @POST("solicitudes")
    Call<Solicitud> crearSolicitud(@Body Solicitud solicitud);
}