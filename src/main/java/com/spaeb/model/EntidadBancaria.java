package com.spaeb.model;

/**
 * Entidad que representa una entidad financiera emisora de extractos.
 *
 * <p>Corresponde a la tabla <code>entidad_bancaria</code> en MySQL.</p>
 * <p>El campo <code>codigoParseo</code> identifica la plantilla de extracción
 * de datos utilizada por el módulo de ingesta (PDF Parser).</p>
 *
 * @author Juan Ignacio Segura
 * @version 1.0
 */
public class EntidadBancaria {

    private int     id;
    private String  nombre;
    private String  codigoParseo;
    private String  descripcion;
    private boolean activo;

    // ── Constructores ───────────────────────────────────────────────────────
    public EntidadBancaria() {}

    public EntidadBancaria(int id, String nombre, String codigoParseo,
                           String descripcion, boolean activo) {
        this.id           = id;
        this.nombre       = nombre;
        this.codigoParseo = codigoParseo;
        this.descripcion  = descripcion;
        this.activo       = activo;
    }

    // ── Getters y Setters ───────────────────────────────────────────────────
    public int    getId()             { return id; }
    public void   setId(int id)       { this.id = id; }

    public String getNombre()              { return nombre; }
    public void   setNombre(String nombre) { this.nombre = nombre; }

    public String getCodigoParseo()              { return codigoParseo; }
    public void   setCodigoParseo(String codigo) { this.codigoParseo = codigo; }

    public String getDescripcion()                  { return descripcion; }
    public void   setDescripcion(String descripcion){ this.descripcion = descripcion; }

    public boolean isActivo()             { return activo; }
    public void    setActivo(boolean act) { this.activo = act; }

    @Override
    public String toString() {
        return "EntidadBancaria{id=" + id + ", nombre='" + nombre
               + "', codigoParseo='" + codigoParseo + "'}";
    }
}
