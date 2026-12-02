package com.example.quizfinal.model;

public class Usuario {
    private String id;
    private String nombre;
    private String correo;
    private String password;
    private String fechaNacimiento;

    // Constructor para crear un usuario nuevo (el id lo genera MockAPI)
    public Usuario(String nombre, String correo, String password, String fechaNacimiento) {
        this.nombre = nombre;
        this.correo = correo;
        this.password = password;
        this.fechaNacimiento = fechaNacimiento;
    }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public String getCorreo() { return correo; }
    public String getPassword() { return password; }
    public String getFechaNacimiento() { return fechaNacimiento; }
}