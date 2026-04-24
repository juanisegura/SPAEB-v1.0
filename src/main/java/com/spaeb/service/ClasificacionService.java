package com.spaeb.service;

import com.spaeb.dao.CriterioClasificacionDAO;
import com.spaeb.dao.MovimientoDAO;
import com.spaeb.model.ColumnaContable;
import com.spaeb.model.CriterioClasificacion;
import com.spaeb.model.Movimiento;

import java.sql.SQLException;
import java.util.List;

/**
 * Servicio de clasificación automática de movimientos bancarios.
 *
 * <p>Implementa el motor de reglas configurables que asigna cada
 * {@link Movimiento} a una {@link ColumnaContable} evaluando los
 * {@link CriterioClasificacion} activos en orden de prioridad.</p>
 *
 * <p>Este servicio representa la lógica de negocio central del sistema SPAEB
 * y forma parte de la Capa de Lógica de Negocio (arquitectura MVC / 3 capas).</p>
 *
 * <p><b>Algoritmo:</b> Para cada movimiento, se recorren los criterios activos
 * ordenados por prioridad. Al primer criterio que coincide, se asigna la columna
 * contable y se pasa al siguiente movimiento (short-circuit).</p>
 *
 * @author Juan Ignacio Segura
 * @version 1.0
 */
public class ClasificacionService {

    private final CriterioClasificacionDAO criterioDAO;
    private final MovimientoDAO            movimientoDAO;

    // ── Constructor ────────────────────────────────────────────────────────
    public ClasificacionService() {
        this.criterioDAO   = new CriterioClasificacionDAO();
        this.movimientoDAO = new MovimientoDAO();
    }

    // ── Clasificación automática ────────────────────────────────────────────

    /**
     * Aplica clasificación automática a todos los movimientos de una lista.
     *
     * <p>Carga los criterios activos desde la base de datos y evalúa cada
     * movimiento. Los movimientos sin coincidencia quedan sin columna asignada
     * para revisión manual posterior.</p>
     *
     * @param movimientos lista de movimientos a clasificar
     * @return ResultadoClasificacion con las métricas del proceso
     * @throws SQLException si ocurre un error de acceso a la base de datos
     */
    public ResultadoClasificacion clasificarAutomaticamente(List<Movimiento> movimientos)
            throws SQLException {
        if (movimientos == null || movimientos.isEmpty()) {
            return new ResultadoClasificacion(0, 0, 0);
        }

        // Cargar criterios activos ordenados por prioridad
        List<CriterioClasificacion> criterios = criterioDAO.listarActivos();

        int clasificados = 0;
        int pendientes   = 0;

        for (Movimiento mov : movimientos) {
            if (mov.getColumnaContable() != null) {
                clasificados++;
                continue; // Ya clasificado, no sobreescribir
            }

            ColumnaContable columnaAsignada = evaluarCriterios(mov.getDescripcion(), criterios);

            if (columnaAsignada != null) {
                mov.setColumnaContable(columnaAsignada);
                mov.setClasificacionManual(false);

                // Persistir si el movimiento ya fue guardado en BD
                if (mov.getId() > 0) {
                    movimientoDAO.actualizarColumna(mov.getId(), columnaAsignada.getId(), false);
                }
                clasificados++;
            } else {
                pendientes++;
            }
        }

        System.out.printf("[Clasificación] Total: %d | Clasificados: %d | Pendientes: %d%n",
            movimientos.size(), clasificados, pendientes);

        return new ResultadoClasificacion(movimientos.size(), clasificados, pendientes);
    }

    /**
     * Clasifica un único movimiento de forma manual (por el usuario).
     *
     * @param movimiento movimiento a clasificar
     * @param columna columna contable asignada manualmente
     * @throws SQLException si ocurre un error de acceso a la base de datos
     */
    public void clasificarManualmente(Movimiento movimiento, ColumnaContable columna)
            throws SQLException {
        movimiento.setColumnaContable(columna);
        movimiento.setClasificacionManual(true);

        if (movimiento.getId() > 0) {
            movimientoDAO.actualizarColumna(movimiento.getId(), columna.getId(), true);
        }
        System.out.printf("[Clasificación Manual] Movimiento '%s' → '%s'%n",
            movimiento.getDescripcion(), columna.getNombre());
    }

    // ── Motor de reglas ─────────────────────────────────────────────────────

    /**
     * Evalúa la descripción de un movimiento contra la lista de criterios,
     * retornando la columna del primer criterio que coincide.
     *
     * @param descripcion texto del movimiento
     * @param criterios lista de criterios ordenados por prioridad
     * @return ColumnaContable asignada, o null si no hay coincidencia
     */
    private ColumnaContable evaluarCriterios(String descripcion,
                                              List<CriterioClasificacion> criterios) {
        for (CriterioClasificacion criterio : criterios) {
            if (criterio.isActivo() && criterio.coincide(descripcion)) {
                return criterio.getColumnaContable();
            }
        }
        return null;
    }

    // ── Clase interna: ResultadoClasificacion ───────────────────────────────

    /**
     * Value object con las métricas del proceso de clasificación automática.
     */
    public static class ResultadoClasificacion {
        private final int total;
        private final int clasificados;
        private final int pendientes;

        public ResultadoClasificacion(int total, int clasificados, int pendientes) {
            this.total        = total;
            this.clasificados = clasificados;
            this.pendientes   = pendientes;
        }

        public int getTotal()         { return total; }
        public int getClasificados()  { return clasificados; }
        public int getPendientes()    { return pendientes; }

        public double getPorcentajeClasificado() {
            return total == 0 ? 0.0 : (clasificados * 100.0 / total);
        }

        @Override
        public String toString() {
            return String.format("Clasificación: %d/%d (%.1f%%) | Pendientes: %d",
                clasificados, total, getPorcentajeClasificado(), pendientes);
        }
    }
}
