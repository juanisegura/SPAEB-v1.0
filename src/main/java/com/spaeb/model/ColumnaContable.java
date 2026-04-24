package com.spaeb.model;

/**
 * Entidad que representa una columna (categoría) contable del sistema.
 *
 * <p>Corresponde a la tabla <code>columna_contable</code> en MySQL.</p>
 * <p>Cada movimiento de un extracto queda asociado a una columna contable
 * luego del proceso de clasificación automática o manual.</p>
 *
 * @author Juan Ignacio Segura
 * @version 1.0
 */
public class ColumnaContable {

    /** Tipo de imputación de la columna en el sistema contable externo. */
    public enum TipoImputacion {
        TOTAL,        // Se imputa el total de la columna como un único asiento
        DISCRIMINADO  // Se imputa movimiento por movimiento
    }

    // ── Atributos ───────────────────────────────────────────────────────────
    private int            id;
    private String         nombre;
    private String         descripcion;
    private TipoImputacion tipoImputacion;
    private boolean        activo;

    // ── Constructores ───────────────────────────────────────────────────────
    public ColumnaContable() {}

    public ColumnaContable(int id, String nombre, String descripcion,
                           TipoImputacion tipoImputacion, boolean activo) {
        this.id             = id;
        this.nombre         = nombre;
        this.descripcion    = descripcion;
        this.tipoImputacion = tipoImputacion;
        this.activo         = activo;
    }

    // ── Getters y Setters ───────────────────────────────────────────────────
    public int    getId()         { return id; }
    public void   setId(int id)   { this.id = id; }

    public String getNombre()              { return nombre; }
    public void   setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion()                  { return descripcion; }
    public void   setDescripcion(String descripcion){ this.descripcion = descripcion; }

    public TipoImputacion getTipoImputacion()              { return tipoImputacion; }
    public void setTipoImputacion(TipoImputacion tipo)     { this.tipoImputacion = tipo; }

    public boolean isActivo()             { return activo; }
    public void    setActivo(boolean act) { this.activo = act; }

    @Override
    public String toString() {
        return "ColumnaContable{id=" + id + ", nombre='" + nombre
               + "', tipo=" + tipoImputacion + "}";
    }
}
