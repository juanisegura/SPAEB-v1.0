package com.spaeb.model;

/**
 * Entidad que representa un usuario del sistema SPAEB.
 *
 * <p>Corresponde a la tabla <code>usuario</code> en MySQL.</p>
 * <p>Roles posibles: ANALISTA, ADMINISTRADOR, AUDITOR.</p>
 *
 * @author Juan Ignacio Segura
 * @version 1.0
 */
public class Usuario {

    // ── Enumeración de roles ────────────────────────────────────────────────
    public enum Rol {
        ANALISTA, ADMINISTRADOR, AUDITOR
    }

    // ── Atributos ───────────────────────────────────────────────────────────
    private int    id;
    private String nombre;
    private String email;
    private String passwordHash;
    private Rol    rol;
    private boolean activo;

    // ── Constructores ───────────────────────────────────────────────────────
    public Usuario() {}

    public Usuario(int id, String nombre, String email, String passwordHash, Rol rol, boolean activo) {
        this.id           = id;
        this.nombre       = nombre;
        this.email        = email;
        this.passwordHash = passwordHash;
        this.rol          = rol;
        this.activo       = activo;
    }

    // ── Getters y Setters ───────────────────────────────────────────────────
    public int    getId()           { return id; }
    public void   setId(int id)     { this.id = id; }

    public String getNombre()             { return nombre; }
    public void   setNombre(String n)     { this.nombre = n; }

    public String getEmail()              { return email; }
    public void   setEmail(String e)      { this.email = e; }

    public String getPasswordHash()             { return passwordHash; }
    public void   setPasswordHash(String ph)    { this.passwordHash = ph; }

    public Rol  getRol()         { return rol; }
    public void setRol(Rol rol)  { this.rol = rol; }

    public boolean isActivo()          { return activo; }
    public void    setActivo(boolean a){ this.activo = a; }

    @Override
    public String toString() {
        return "Usuario{id=" + id + ", nombre='" + nombre + "', rol=" + rol + "}";
    }
}
