package com.spaeb.controller;

import com.spaeb.config.DatabaseConfig;
import com.spaeb.dao.ExtractoDAO;
import com.spaeb.dao.MovimientoDAO;
import com.spaeb.model.EntidadBancaria;
import com.spaeb.model.Extracto;
import com.spaeb.model.Movimiento;
import com.spaeb.service.ClasificacionService;
import com.spaeb.service.PdfParserService;

import java.sql.SQLException;
import java.util.List;

/**
 * Controlador del flujo de carga y clasificación de extractos bancarios.
 *
 * <p>Implementa la capa de <b>Controlador</b> del patrón MVC. Orquesta
 * la interacción entre la Vista, los Servicios y los DAOs para los
 * casos de uso CU01 (Cargar extracto) y CU02 (Clasificar movimientos).</p>
 *
 * @author Juan Ignacio Segura
 * @version 1.0
 */
public class ExtractoController {

    private final PdfParserService       parserService;
    private final ClasificacionService   clasificacionService;
    private final ExtractoDAO            extractoDAO;
    private final MovimientoDAO          movimientoDAO;

    // ── Constructor ────────────────────────────────────────────────────────
    public ExtractoController() {
        this.parserService       = new PdfParserService();
        this.clasificacionService = new ClasificacionService();
        this.extractoDAO         = new ExtractoDAO();
        this.movimientoDAO       = new MovimientoDAO();
    }

    // ── CU01: Cargar extracto ───────────────────────────────────────────────

    /**
     * Ejecuta el flujo completo de carga de un extracto bancario PDF.
     *
     * <p>Pasos:
     * <ol>
     *   <li>Parsea el PDF y extrae datos del extracto y movimientos.</li>
     *   <li>Persiste el extracto en MySQL (tabla extracto).</li>
     *   <li>Persiste los movimientos en lote (batch insert).</li>
     *   <li>Ejecuta clasificación automática.</li>
     *   <li>Actualiza estado del extracto a CLASIFICADO si todos clasificados.</li>
     * </ol>
     * </p>
     *
     * @param pdfPath   ruta al archivo PDF
     * @param entidad   entidad bancaria identificada
     * @param idUsuario id del usuario que realiza la carga
     * @return Extracto cargado y clasificado
     * @throws Exception si ocurre algún error en el proceso
     */
    public Extracto cargarExtracto(String pdfPath, EntidadBancaria entidad, int idUsuario)
            throws Exception {
        DatabaseConfig db = DatabaseConfig.getInstance();
        db.beginTransaction();
        try {
            // 1. Parsear PDF
            Extracto extracto = parserService.procesarPdf(pdfPath, entidad, idUsuario);

            // 2. Persistir extracto
            int idExtracto = extractoDAO.insertar(extracto);
            if (idExtracto < 0) throw new RuntimeException("No se pudo persistir el extracto.");

            // 3. Asignar id de extracto a movimientos y persistir en lote
            List<Movimiento> movimientos = extracto.getMovimientos();
            movimientos.forEach(m -> m.setIdExtracto(idExtracto));
            movimientoDAO.insertarLote(movimientos);

            db.commit();

            // 4. Clasificación automática (fuera de transacción principal)
            ClasificacionService.ResultadoClasificacion resultado =
                clasificacionService.clasificarAutomaticamente(movimientos);
            System.out.println("[ExtractoController] " + resultado);

            // 5. Actualizar estado si completamente clasificado
            if (extracto.estaCompletamenteClasificado()) {
                extractoDAO.actualizarEstado(idExtracto, Extracto.Estado.CLASIFICADO);
                extracto.setEstado(Extracto.Estado.CLASIFICADO);
            }

            return extracto;

        } catch (Exception e) {
            db.rollback();
            throw e;
        }
    }

    // ── CU02: Clasificar movimientos ────────────────────────────────────────

    /**
     * Retorna los movimientos pendientes de clasificación de un extracto.
     *
     * @param idExtracto id del extracto
     * @return lista de movimientos sin columna contable asignada
     * @throws SQLException si ocurre un error de base de datos
     */
    public List<Movimiento> obtenerMovimientosSinClasificar(int idExtracto)
            throws SQLException {
        return movimientoDAO.listarSinClasificar(idExtracto);
    }

    /**
     * Marca un extracto como completamente clasificado y actualiza su estado.
     *
     * @param idExtracto id del extracto
     * @throws SQLException si ocurre un error de base de datos
     */
    public void confirmarClasificacion(int idExtracto) throws SQLException {
        extractoDAO.actualizarEstado(idExtracto, Extracto.Estado.CLASIFICADO);
        System.out.println("[ExtractoController] Extracto " + idExtracto + " marcado como CLASIFICADO.");
    }

    // ── Consultas ───────────────────────────────────────────────────────────

    /**
     * Retorna todos los extractos registrados en el sistema.
     *
     * @return lista de extractos ordenada por fecha
     * @throws SQLException si ocurre un error de base de datos
     */
    public List<Extracto> listarExtractos() throws SQLException {
        return extractoDAO.listarTodos();
    }

    /**
     * Retorna los movimientos de un extracto con su columna contable asignada.
     *
     * @param idExtracto id del extracto
     * @return lista de movimientos
     * @throws SQLException si ocurre un error de base de datos
     */
    public List<Movimiento> obtenerMovimientos(int idExtracto) throws SQLException {
        return movimientoDAO.listarPorExtracto(idExtracto);
    }
}
