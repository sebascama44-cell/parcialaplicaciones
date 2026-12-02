package com.example.quizfinal.model;

public class Solicitud {
    private String id;
    private String usuarioId;
    private String pelicula;

    public Solicitud(String usuarioId, String pelicula) {
        this.usuarioId = usuarioId;
        this.pelicula = pelicula;
    }

    public String getId() { return id; }
    public String getUsuarioId() { return usuarioId; }
    public String getPelicula() { return pelicula; }
}