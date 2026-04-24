package com.spaeb.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidad que representa el resultado de una conciliación bancaria.
 *
 * <p>Corresponde a la tabla <code>conciliacion</code> en MySQL.</p>
 * <p>Registra el saldo calculado, la diferencia con el saldo del extracto,
 * el usuario que la ejecutó y el estado resultante.</p>
 *
 * @author Juan Ignacio Segura
 * @version 1.0
 */
public class Conciliacion {

    public enum Estado {
        CONCILIADO,
        CONCILIADO_CON_DIFERENCIAS
    }

    // ── Atributos ───────────────────────────────────────────────────────────
    private int           id;
    private int           idExtracto;
    private BigDecimal    saldoCalculado;
    private BigDecimal    diferencia;
    private LocalDateTime fechaConciliacion;
    private int           idUsuario;
    private Estado        estado;
    private String        observaciones;

    // ── Constructores ───────────────────────────────────────────────────────
    public Conciliacion() {}

    public Conciliacion(int idExtracto, BigDecimal saldoCalculado,
                        BigDecimal diferencia, int idUsuario, Estado estado) {
        this.idExtracto       = idExtracto;
        this.saldoCalculado   = saldoCalculado;
        this.diferencia       = diferencia;
        this.idUsuario        = idUsuario;
        this.estado           = estado;
        this.fechaConciliacion = LocalDateTime.now();
    }

    // ── Getters y Setters ───────────────────────────────────────────────────
    public int  getId()         { return id; }
    public void setId(int id)   { this.id = id; }

    public int  getIdExtracto()         { return idExtracto; }
    public void setIdExtracto(int ide)  { this.idExtracto = ide; }

    public BigDecimal getSaldoCalculado()               { return saldoCalculado; }
    public void       setSaldoCalculado(BigDecimal sc)  { this.saldoCalculado = sc; }

    public BigDecimal getDiferencia()               { return diferencia; }
    public void       setDiferencia(BigDecimal d)   { this.diferencia = d; }

    public LocalDateTime getFechaConciliacion()               { return fechaConciliacion; }
    public void          setFechaConciliacion(LocalDateTime f){ this.fechaConciliacion = f; }

    public int  getIdUsuario()         { return idUsuario; }
    public void setIdUsuario(int idU)  { this.idUsuario = idU; }

    public Estado getEstado()           { return estado; }
    public void   setEstado(Estado e)   { this.estado = e; }

    public String getObservaciones()                  { return observaciones; }
    public void   setObservaciones(String obs)        { this.observaciones = obs; }

    @Override
    public String toString() {
        return "Conciliacion{idExtracto=" + idExtracto
               + ", saldoCalculado=" + saldoCalculado
               + ", diferencia=" + diferencia
               + ", estado=" + estado + "}";
    }
}
