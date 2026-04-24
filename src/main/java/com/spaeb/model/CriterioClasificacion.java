package com.spaeb.model;

import java.time.LocalDateTime;

/**
 * Entidad que representa una regla de clasificación automática de movimientos.
 *
 * <p>Corresponde a la tabla <code>criterio_clasificacion</code> en MySQL.</p>
 * <p>Un criterio puede definirse como patrón de texto (contiene) o como
 * expresión regular (regex). La prioridad determina el orden de evaluación
 * (menor número = mayor prioridad).</p>
 *
 * @author Juan Ignacio Segura
 * @version 1.0
 */
public class CriterioClasificacion {

    private int             id;
    private String          patronTexto;
    private String          regex;
    private ColumnaContable columnaContable;
    private int             prioridad;
    private boolean         activo;
    private LocalDateTime   fechaCreacion;

    // ── Constructores ───────────────────────────────────────────────────────
    public CriterioClasificacion() {}

    public CriterioClasificacion(String patronTexto, String regex,
                                  ColumnaContable columnaContable,
                                  int prioridad) {
        this.patronTexto     = patronTexto;
        this.regex           = regex;
        this.columnaContable = columnaContable;
        this.prioridad       = prioridad;
        this.activo          = true;
        this.fechaCreacion   = LocalDateTime.now();
    }

    /**
     * Evalúa si la descripción del movimiento coincide con este criterio.
     * Primero evalúa el patrón de texto (contains, case-insensitive);
     * si hay regex, la evalúa también.
     *
     * @param descripcionMovimiento texto de descripción del movimiento
     * @return true si hay coincidencia
     */
    public boolean coincide(String descripcionMovimiento) {
        if (descripcionMovimiento == null) return false;
        String desc = descripcionMovimiento.toUpperCase();

        // Evaluar patrón de texto simple
        if (patronTexto != null && !patronTexto.isBlank()) {
            if (desc.contains(patronTexto.toUpperCase())) return true;
        }

        // Evaluar expresión regular
        if (regex != null && !regex.isBlank()) {
            if (desc.matches("(?i)" + regex)) return true;
        }

        return false;
    }

    // ── Getters y Setters ───────────────────────────────────────────────────
    public int    getId()         { return id; }
    public void   setId(int id)   { this.id = id; }

    public String getPatronTexto()               { return patronTexto; }
    public void   setPatronTexto(String pt)      { this.patronTexto = pt; }

    public String getRegex()              { return regex; }
    public void   setRegex(String regex)  { this.regex = regex; }

    public ColumnaContable getColumnaContable()               { return columnaContable; }
    public void setColumnaContable(ColumnaContable col)       { this.columnaContable = col; }

    public int  getPrioridad()          { return prioridad; }
    public void setPrioridad(int p)     { this.prioridad = p; }

    public boolean isActivo()             { return activo; }
    public void    setActivo(boolean act) { this.activo = act; }

    public LocalDateTime getFechaCreacion()               { return fechaCreacion; }
    public void          setFechaCreacion(LocalDateTime fc){ this.fechaCreacion = fc; }

    @Override
    public String toString() {
        return "CriterioClasificacion{id=" + id
               + ", patron='" + patronTexto + "'"
               + ", regex='" + regex + "'"
               + ", columna=" + (columnaContable != null ? columnaContable.getNombre() : "null")
               + ", prioridad=" + prioridad + "}";
    }
}
