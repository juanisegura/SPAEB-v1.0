package com.spaeb.dao;

import com.spaeb.config.DatabaseConfig;
import com.spaeb.model.ColumnaContable;
import com.spaeb.model.Movimiento;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para la entidad {@link Movimiento}.
 *
 * <p>Gestiona la persistencia de movimientos bancarios en la tabla
 * <code>movimiento</code> de MySQL 8.0.</p>
 *
 * @author Juan Ignacio Segura
 * @version 1.0
 */
public class MovimientoDAO {

    private static final String INSERT =
        "INSERT INTO movimiento (id_extracto, fecha, descripcion, importe, " +
        "tipo, saldo_parcial, id_columna_contable, clasificacion_manual) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SELECT_BY_EXTRACTO =
        "SELECT m.*, cc.nombre AS nombre_columna, cc.tipo_imputacion " +
        "FROM movimiento m " +
        "LEFT JOIN columna_contable cc ON m.id_columna_contable = cc.id " +
        "WHERE m.id_extracto = ? " +
        "ORDER BY m.fecha, m.id";

    private static final String UPDATE_COLUMNA =
        "UPDATE movimiento SET id_columna_contable = ?, clasificacion_manual = ? WHERE id = ?";

    private static final String SELECT_SIN_CLASIFICAR =
        "SELECT m.* FROM movimiento m " +
        "WHERE m.id_extracto = ? AND m.id_columna_contable IS NULL";

    // ── INSERT EN LOTE ───────────────────────────────────────────────────────

    /**
     * Inserta una lista de movimientos en lote (batch insert).
     * Más eficiente que insertar uno por uno.
     *
     * @param movimientos lista de movimientos a insertar
     * @throws SQLException si ocurre un error de base de datos
     */
    public void insertarLote(List<Movimiento> movimientos) throws SQLException {
        if (movimientos == null || movimientos.isEmpty()) return;

        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            for (Movimiento m : movimientos) {
                ps.setInt    (1, m.getIdExtracto());
                ps.setDate   (2, Date.valueOf(m.getFecha()));
                ps.setString (3, m.getDescripcion());
                ps.setBigDecimal(4, m.getImporte());
                ps.setString (5, m.getTipo().name());
                ps.setBigDecimal(6, m.getSaldoParcial());
                if (m.getColumnaContable() != null) {
                    ps.setInt(7, m.getColumnaContable().getId());
                } else {
                    ps.setNull(7, Types.INTEGER);
                }
                ps.setBoolean(8, m.isClasificacionManual());
                ps.addBatch();
            }
            ps.executeBatch();

            // Recuperar IDs generados
            try (ResultSet keys = ps.getGeneratedKeys()) {
                int idx = 0;
                while (keys.next() && idx < movimientos.size()) {
                    movimientos.get(idx++).setId(keys.getInt(1));
                }
            }
        }
    }

    // ── SELECT BY EXTRACTO ───────────────────────────────────────────────────

    /**
     * Retorna todos los movimientos de un extracto, con su columna contable.
     *
     * @param idExtracto id del extracto
     * @return lista de movimientos
     * @throws SQLException si ocurre un error de base de datos
     */
    public List<Movimiento> listarPorExtracto(int idExtracto) throws SQLException {
        List<Movimiento> lista = new ArrayList<>();
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(SELECT_BY_EXTRACTO)) {
            ps.setInt(1, idExtracto);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearMovimiento(rs));
                }
            }
        }
        return lista;
    }

    // ── UPDATE COLUMNA ────────────────────────────────────────────────────────

    /**
     * Asigna una columna contable a un movimiento (clasificación).
     *
     * @param idMovimiento id del movimiento
     * @param idColumna id de la columna contable
     * @param esManual true si la clasificación fue hecha manualmente por el usuario
     * @throws SQLException si ocurre un error de base de datos
     */
    public void actualizarColumna(int idMovimiento, int idColumna, boolean esManual)
            throws SQLException {
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(UPDATE_COLUMNA)) {
            ps.setInt    (1, idColumna);
            ps.setBoolean(2, esManual);
            ps.setInt    (3, idMovimiento);
            ps.executeUpdate();
        }
    }

    // ── SELECT SIN CLASIFICAR ─────────────────────────────────────────────────

    /**
     * Retorna los movimientos de un extracto que aún no tienen columna contable.
     *
     * @param idExtracto id del extracto
     * @return lista de movimientos sin clasificar
     * @throws SQLException si ocurre un error de base de datos
     */
    public List<Movimiento> listarSinClasificar(int idExtracto) throws SQLException {
        List<Movimiento> lista = new ArrayList<>();
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(SELECT_SIN_CLASIFICAR)) {
            ps.setInt(1, idExtracto);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearMovimiento(rs));
                }
            }
        }
        return lista;
    }

    // ── MAPPING ───────────────────────────────────────────────────────────────

    private Movimiento mapearMovimiento(ResultSet rs) throws SQLException {
        Movimiento m = new Movimiento();
        m.setId(rs.getInt("id"));
        m.setIdExtracto(rs.getInt("id_extracto"));
        m.setFecha(rs.getDate("fecha").toLocalDate());
        m.setDescripcion(rs.getString("descripcion"));
        m.setImporte(rs.getBigDecimal("importe"));
        m.setTipo(Movimiento.Tipo.valueOf(rs.getString("tipo")));
        m.setSaldoParcial(rs.getBigDecimal("saldo_parcial"));
        m.setClasificacionManual(rs.getBoolean("clasificacion_manual"));

        // Columna contable (puede ser null si no clasificado)
        int idColumna = rs.getInt("id_columna_contable");
        if (!rs.wasNull()) {
            ColumnaContable col = new ColumnaContable();
            col.setId(idColumna);
            col.setNombre(rs.getString("nombre_columna"));
            String tipoImp = rs.getString("tipo_imputacion");
            if (tipoImp != null) {
                col.setTipoImputacion(ColumnaContable.TipoImputacion.valueOf(tipoImp));
            }
            m.setColumnaContable(col);
        }
        return m;
    }
}
