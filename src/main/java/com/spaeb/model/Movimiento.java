package com.spaeb.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Entidad que representa un movimiento individual de un extracto bancario.
 *
 * <p>Corresponde a la tabla <code>movimiento</code> en MySQL.</p>
 * <p>Cada movimiento puede ser de tipo Débito (D) o Crédito (C) y queda
 * asignado a una {@link ColumnaContable} tras el proceso de clasificación.</p>
 *
 * @author Juan Ignacio Segura
 * @version 1.0
 */
public class Movimiento {

    /** Tipo de movimiento: D = Débito, C = Crédito */
    public enum Tipo { D, C }

    // ── Atributos ───────────────────────────────────────────────────────────
    private int            id;
    private int            idExtracto;
    private LocalDate      fecha;
    private String         descripcion;
    private BigDecimal     importe;
    private Tipo           tipo;
    private BigDecimal     saldoParcial;
    private ColumnaContable columnaContable;
    private boolean        clasificacionManual;

    // ── Constructores ───────────────────────────────────────────────────────
    public Movimiento() {}

    public Movimiento(int idExtracto, LocalDate fecha, String descripcion,
                      BigDecimal importe, Tipo tipo, BigDecimal saldoParcial) {
        this.idExtracto   = idExtracto;
        this.fecha        = fecha;
        this.descripcion  = descripcion;
        this.importe      = importe;
        this.tipo         = tipo;
        this.saldoParcial = saldoParcial;
    }

    // ── Getters y Setters ───────────────────────────────────────────────────
    public int        getId()          { return id; }
    public void       setId(int id)    { this.id = id; }

    public int        getIdExtracto()          { return idExtracto; }
    public void       setIdExtracto(int ide)   { this.idExtracto = ide; }

    public LocalDate  getFecha()               { return fecha; }
    public void       setFecha(LocalDate f)    { this.fecha = f; }

    public String     getDescripcion()              { return descripcion; }
    public void       setDescripcion(String desc)   { this.descripcion = desc; }

    public BigDecimal getImporte()               { return importe; }
    public void       setImporte(BigDecimal imp) { this.importe = imp; }

    public Tipo       getTipo()          { return tipo; }
    public void       setTipo(Tipo tipo) { this.tipo = tipo; }

    public BigDecimal getSaldoParcial()               { return saldoParcial; }
    public void       setSaldoParcial(BigDecimal sp)  { this.saldoParcial = sp; }

    public ColumnaContable getColumnaContable()                      { return columnaContable; }
    public void            setColumnaContable(ColumnaContable col)   { this.columnaContable = col; }

    public boolean isClasificacionManual()             { return clasificacionManual; }
    public void    setClasificacionManual(boolean cm)  { this.clasificacionManual = cm; }

    /**
     * Retorna el importe con signo: negativo para débitos, positivo para créditos.
     * Útil para el cálculo de la conciliación.
     */
    public BigDecimal getImporteConSigno() {
        return tipo == Tipo.D ? importe.negate() : importe;
    }

    @Override
    public String toString() {
        return "Movimiento{id=" + id + ", fecha=" + fecha
               + ", descripcion='" + descripcion + "', importe=" + importe
               + ", tipo=" + tipo + ", columna="
               + (columnaContable != null ? columnaContable.getNombre() : "SIN CLASIFICAR") + "}";
    }
}
