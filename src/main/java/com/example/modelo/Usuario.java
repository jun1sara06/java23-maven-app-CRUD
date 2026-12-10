package com.example.modelo;

import java.util.Objects;

/**
 * Entidad de dominio que representa a un usuario del sistema.
 */
public class Usuario {

    private Long id;
    private String nombre;
    private String email;
    private String password;
    private boolean activo;

    public Usuario() {
        this.activo = true;
    }

    public Usuario(String nombre, String email, String password) {
        this(null, nombre, email, password, true);
    }

    public Usuario(Long id, String nombre, String email, String password, boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.email = email;
        this.password = password;
        this.activo = activo;
    }

    /**
     * Constructor copia para evitar mutaciones externas accidentales.
     */
    public Usuario(Usuario otro) {
        Objects.requireNonNull(otro, "El usuario a copiar no puede ser nulo");
        this.id = otro.id;
        this.nombre = otro.nombre;
        this.email = otro.email;
        this.password = otro.password;
        this.activo = otro.activo;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Usuario usuario)) {
            return false;
        }
        return activo == usuario.activo
                && Objects.equals(id, usuario.id)
                && Objects.equals(nombre, usuario.nombre)
                && Objects.equals(email, usuario.email)
                && Objects.equals(password, usuario.password);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, nombre, email, password, activo);
    }

    @Override
    public String toString() {
        return "Usuario{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", email='" + email + '\'' +
                ", activo=" + activo +
                '}';
    }
}
