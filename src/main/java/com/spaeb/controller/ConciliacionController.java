package com.spaeb.controller;

import com.spaeb.dao.ConciliacionDAO;
import com.spaeb.model.Conciliacion;
import com.spaeb.service.ConciliacionService;
import com.spaeb.service.ConciliacionService.ResultadoConciliacion;

import java.sql.SQLException;
import java.util.List;

/**
 * Controlador del proceso de conciliación bancaria.
 *
 * <p>Implementa la capa de <b>Controlador</b> del patrón MVC para los
 * casos de uso CU03 (Ejecutar conciliación) y CU04 (Consultar detalle).</p>
 *
 * @author Juan Ignacio Segura
 * @version 1.0
 */
public class ConciliacionController {

    private final ConciliacionService conciliacionService;
    private final ConciliacionDAO     conciliacionDAO;

    // ── Constructor ────────────────────────────────────────────────────────
    public ConciliacionController() {
        this.conciliacionService = new ConciliacionService();
        this.conciliacionDAO     = new ConciliacionDAO();
    }

    // ── CU03: Ejecutar conciliación ─────────────────────────────────────────

    /**
     * Ejecuta la conciliación bancaria de un extracto.
     *
     * @param idExtracto id del extracto a conciliar
     * @param idUsuario  id del usuario que ejecuta la conciliación
     * @return resultado detallado de la conciliación
     * @throws SQLException       si ocurre un error de base de datos
     * @throws IllegalStateException si el extracto no está en estado CLASIFICADO
     */
    public ResultadoConciliacion ejecutarConciliacion(int idExtracto, int idUsuario)
            throws SQLException {
        return conciliacionService.conciliar(idExtracto, idUsuario);
    }

    // ── CU04: Consultar historial ────────────────────────────────────────────

    /**
     * Retorna el historial completo de conciliaciones registradas.
     *
     * @return lista de conciliaciones ordenada por fecha descendente
     * @throws SQLException si ocurre un error de base de datos
     */
    public List<Conciliacion> listarHistorial() throws SQLException {
        return conciliacionDAO.listarTodas();
    }

    /**
     * Busca la conciliación de un extracto específico.
     *
     * @param idExtracto id del extracto
     * @return Conciliacion asociada, o null si no fue conciliado
     * @throws SQLException si ocurre un error de base de datos
     */
    public Conciliacion buscarPorExtracto(int idExtracto) throws SQLException {
        return conciliacionDAO.buscarPorExtracto(idExtracto);
    }
}
