package com.spaeb.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad que representa un extracto bancario procesado por SPAEB.
 *
 * <p>Corresponde a la tabla <code>extracto</code> en MySQL.</p>
 * <p>Contiene la lista de {@link Movimiento}s extraídos del PDF y
 * el estado del proceso: PENDIENTE → CLASIFICADO → CONCILIADO.</p>
 *
 * @author Juan Ignacio Segura
 * @version 1.0
 */
public class Extracto {

    /** Estados del extracto a lo largo del proceso. */
    public enum Estado {
        PENDIENTE_CLASIFICACION,
        CLASIFICADO,
        CONCILIADO,
        CONCILIADO_CON_DIFERENCIAS
    }

    // ── Atributos ───────────────────────────────────────────────────────────
    private int             id;
    private EntidadBancaria entidadBancaria;
    private String          numeroCuenta;
    private LocalDate       fechaInicio;
    private LocalDate       fechaFin;
    private BigDecimal      saldoInicial;
    private BigDecimal      saldoFinal;
    private LocalDateTime   fechaProcesamiento;
    private String          archivoPdfPath;
    private int             idUsuarioProcesamiento;
    private Estado          estado;
    private List<Movimiento> movimientos;

    // ── Constructores ───────────────────────────────────────────────────────
    public Extracto() {
        this.movimientos       = new ArrayList<>();
        this.estado            = Estado.PENDIENTE_CLASIFICACION;
        this.fechaProcesamiento = LocalDateTime.now();
    }

    public Extracto(EntidadBancaria entidad, String numeroCuenta,
                    LocalDate fechaInicio, LocalDate fechaFin,
                    BigDecimal saldoInicial, BigDecimal saldoFinal,
                    String archivoPdfPath, int idUsuario) {
        this();
        this.entidadBancaria       = entidad;
        this.numeroCuenta          = numeroCuenta;
        this.fechaInicio           = fechaInicio;
        this.fechaFin              = fechaFin;
        this.saldoInicial          = saldoInicial;
        this.saldoFinal            = saldoFinal;
        this.archivoPdfPath        = archivoPdfPath;
        this.idUsuarioProcesamiento = idUsuario;
    }

    // ── Métodos de negocio ──────────────────────────────────────────────────

    /**
     * Agrega un movimiento a la lista del extracto.
     * @param m movimiento a agregar
     */
    public void agregarMovimiento(Movimiento m) {
        if (m != null) {
            m.setIdExtracto(this.id);
            this.movimientos.add(m);
        }
    }

    /**
     * Retorna la cantidad de movimientos sin columna contable asignada.
     */
    public long cantidadMovimientosSinClasificar() {
        return movimientos.stream()
            .filter(m -> m.getColumnaContable() == null)
            .count();
    }

    /**
     * Indica si todos los movimientos están clasificados.
     */
    public boolean estaCompletamenteClasificado() {
        return !movimientos.isEmpty() && cantidadMovimientosSinClasificar() == 0;
    }

    // ── Getters y Setters ───────────────────────────────────────────────────
    public int    getId()         { return id; }
    public void   setId(int id)   { this.id = id; }

    public EntidadBancaria getEntidadBancaria()               { return entidadBancaria; }
    public void setEntidadBancaria(EntidadBancaria e)         { this.entidadBancaria = e; }

    public String getNumeroCuenta()               { return numeroCuenta; }
    public void   setNumeroCuenta(String nc)      { this.numeroCuenta = nc; }

    public LocalDate getFechaInicio()               { return fechaInicio; }
    public void      setFechaInicio(LocalDate fi)   { this.fechaInicio = fi; }

    public LocalDate getFechaFin()               { return fechaFin; }
    public void      setFechaFin(LocalDate ff)   { this.fechaFin = ff; }

    public BigDecimal getSaldoInicial()               { return saldoInicial; }
    public void       setSaldoInicial(BigDecimal si)  { this.saldoInicial = si; }

    public BigDecimal getSaldoFinal()               { return saldoFinal; }
    public void       setSaldoFinal(BigDecimal sf)  { this.saldoFinal = sf; }

    public LocalDateTime getFechaProcesamiento()               { return fechaProcesamiento; }
    public void          setFechaProcesamiento(LocalDateTime fp){ this.fechaProcesamiento = fp; }

    public String getArchivoPdfPath()               { return archivoPdfPath; }
    public void   setArchivoPdfPath(String path)    { this.archivoPdfPath = path; }

    public int  getIdUsuarioProcesamiento()          { return idUsuarioProcesamiento; }
    public void setIdUsuarioProcesamiento(int idU)   { this.idUsuarioProcesamiento = idU; }

    public Estado getEstado()           { return estado; }
    public void   setEstado(Estado e)   { this.estado = e; }

    public List<Movimiento> getMovimientos()                  { return movimientos; }
    public void             setMovimientos(List<Movimiento> m){ this.movimientos = m; }

    @Override
    public String toString() {
        return "Extracto{id=" + id + ", entidad=" + entidadBancaria.getNombre()
               + ", cuenta=" + numeroCuenta + ", periodo=" + fechaInicio
               + "/" + fechaFin + ", estado=" + estado
               + ", movimientos=" + movimientos.size() + "}";
    }
}
