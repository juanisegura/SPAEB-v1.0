package com.spaeb.service;

import com.spaeb.config.DatabaseConfig;
import com.spaeb.dao.ConciliacionDAO;
import com.spaeb.dao.ExtractoDAO;
import com.spaeb.dao.MovimientoDAO;
import com.spaeb.model.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Servicio de conciliación bancaria automática.
 *
 * <p>Implementa el proceso central del sistema SPAEB:
 * verificar que {@code saldo_inicial + Σ movimientos = saldo_final}.</p>
 *
 * <p>Genera un {@link ResultadoConciliacion} con el resultado discriminado
 * por columna contable, diferencias detectadas y el estado final
 * (CONCILIADO o CONCILIADO_CON_DIFERENCIAS).</p>
 *
 * @author Juan Ignacio Segura
 * @version 1.0
 */
public class ConciliacionService {

    private static final BigDecimal TOLERANCIA = new BigDecimal("0.01"); // centavo

    private final MovimientoDAO   movimientoDAO;
    private final ConciliacionDAO conciliacionDAO;
    private final ExtractoDAO     extractoDAO;

    // ── Constructor ────────────────────────────────────────────────────────
    public ConciliacionService() {
        this.movimientoDAO   = new MovimientoDAO();
        this.conciliacionDAO = new ConciliacionDAO();
        this.extractoDAO     = new ExtractoDAO();
    }

    // ── Conciliación ────────────────────────────────────────────────────────

    /**
     * Ejecuta la conciliación bancaria sobre un extracto completamente clasificado.
     *
     * <p>Algoritmo:
     * <ol>
     *   <li>Verifica que el extracto exista y esté clasificado.</li>
     *   <li>Carga todos los movimientos con sus columnas contables.</li>
     *   <li>Calcula saldo teórico: saldo_inicial + Σ(créditos) - Σ(débitos).</li>
     *   <li>Compara con saldo_final del extracto.</li>
     *   <li>Persiste el resultado y actualiza el estado del extracto.</li>
     * </ol>
     * </p>
     *
     * @param idExtracto id del extracto a conciliar
     * @param idUsuario  id del usuario que ejecuta la conciliación
     * @return ResultadoConciliacion con el detalle completo
     * @throws SQLException       si ocurre un error de base de datos
     * @throws IllegalStateException si el extracto no está en estado CLASIFICADO
     */
    public ResultadoConciliacion conciliar(int idExtracto, int idUsuario)
            throws SQLException {
        DatabaseConfig db = DatabaseConfig.getInstance();

        // 1. Cargar extracto
        Extracto extracto = extractoDAO.buscarPorId(idExtracto);
        if (extracto == null) {
            throw new IllegalArgumentException("Extracto no encontrado: " + idExtracto);
        }
        if (extracto.getEstado() != Extracto.Estado.CLASIFICADO) {
            throw new IllegalStateException(
                "El extracto debe estar en estado CLASIFICADO para conciliar. " +
                "Estado actual: " + extracto.getEstado());
        }

        // 2. Cargar movimientos con columnas contables
        List<Movimiento> movimientos = movimientoDAO.listarPorExtracto(idExtracto);
        extracto.setMovimientos(movimientos);

        // 3. Calcular saldo teórico
        BigDecimal saldoCalculado = extracto.getSaldoInicial();
        for (Movimiento m : movimientos) {
            saldoCalculado = saldoCalculado.add(m.getImporteConSigno());
        }
        saldoCalculado = saldoCalculado.setScale(2, RoundingMode.HALF_UP);

        // 4. Calcular diferencia
        BigDecimal diferencia = saldoCalculado.subtract(extracto.getSaldoFinal())
                                              .abs()
                                              .setScale(2, RoundingMode.HALF_UP);

        // 5. Determinar estado
        boolean conciliado = diferencia.compareTo(TOLERANCIA) <= 0;
        Conciliacion.Estado estadoConciliacion = conciliado
            ? Conciliacion.Estado.CONCILIADO
            : Conciliacion.Estado.CONCILIADO_CON_DIFERENCIAS;
        Extracto.Estado estadoExtracto = conciliado
            ? Extracto.Estado.CONCILIADO
            : Extracto.Estado.CONCILIADO_CON_DIFERENCIAS;

        // 6. Agrupar movimientos por columna contable
        Map<String, List<Movimiento>> porColumna = movimientos.stream()
            .filter(m -> m.getColumnaContable() != null)
            .collect(Collectors.groupingBy(m -> m.getColumnaContable().getNombre()));

        // 7. Calcular totales por columna
        Map<String, BigDecimal> totalesPorColumna = new LinkedHashMap<>();
        porColumna.forEach((nombreColumna, movs) -> {
            BigDecimal total = movs.stream()
                .map(Movimiento::getImporteConSigno)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
            totalesPorColumna.put(nombreColumna, total);
        });

        // 8. Persistir conciliación (transacción)
        db.beginTransaction();
        try {
            Conciliacion conciliacion = new Conciliacion(
                idExtracto, saldoCalculado, diferencia, idUsuario, estadoConciliacion
            );
            conciliacionDAO.insertar(conciliacion);
            extractoDAO.actualizarEstado(idExtracto, estadoExtracto);
            db.commit();

            System.out.printf("[Conciliación] Extracto %d | SaldoInicial: %.2f | " +
                "Calculado: %.2f | Final: %.2f | Diferencia: %.2f | Estado: %s%n",
                idExtracto,
                extracto.getSaldoInicial(),
                saldoCalculado,
                extracto.getSaldoFinal(),
                diferencia,
                estadoConciliacion);

            return new ResultadoConciliacion(
                extracto, saldoCalculado, diferencia,
                estadoConciliacion, porColumna, totalesPorColumna
            );
        } catch (SQLException e) {
            db.rollback();
            throw e;
        }
    }

    // ── Value Object: ResultadoConciliacion ─────────────────────────────────

    /**
     * Contiene el resultado detallado de una ejecución de conciliación.
     */
    public static class ResultadoConciliacion {
        private final Extracto                        extracto;
        private final BigDecimal                      saldoCalculado;
        private final BigDecimal                      diferencia;
        private final Conciliacion.Estado             estado;
        private final Map<String, List<Movimiento>>   movimientosPorColumna;
        private final Map<String, BigDecimal>          totalesPorColumna;

        public ResultadoConciliacion(Extracto extracto,
                                     BigDecimal saldoCalculado,
                                     BigDecimal diferencia,
                                     Conciliacion.Estado estado,
                                     Map<String, List<Movimiento>> movimientosPorColumna,
                                     Map<String, BigDecimal> totalesPorColumna) {
            this.extracto              = extracto;
            this.saldoCalculado        = saldoCalculado;
            this.diferencia            = diferencia;
            this.estado                = estado;
            this.movimientosPorColumna = movimientosPorColumna;
            this.totalesPorColumna     = totalesPorColumna;
        }

        public boolean isConciliado() {
            return estado == Conciliacion.Estado.CONCILIADO;
        }

        public Extracto                       getExtracto()              { return extracto; }
        public BigDecimal                     getSaldoCalculado()        { return saldoCalculado; }
        public BigDecimal                     getDiferencia()            { return diferencia; }
        public Conciliacion.Estado            getEstado()                { return estado; }
        public Map<String, List<Movimiento>>  getMovimientosPorColumna() { return movimientosPorColumna; }
        public Map<String, BigDecimal>        getTotalesPorColumna()     { return totalesPorColumna; }

        @Override
        public String toString() {
            return String.format(
                "Conciliación | Extracto: %d | Calculado: %.2f | Final: %.2f | " +
                "Diferencia: %.2f | Estado: %s",
                extracto.getId(), saldoCalculado,
                extracto.getSaldoFinal(), diferencia, estado);
        }
    }
}
