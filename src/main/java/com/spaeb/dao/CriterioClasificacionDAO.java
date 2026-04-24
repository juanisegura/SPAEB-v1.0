package com.spaeb.dao;

import com.spaeb.config.DatabaseConfig;
import com.spaeb.model.ColumnaContable;
import com.spaeb.model.CriterioClasificacion;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para la entidad {@link CriterioClasificacion}.
 *
 * <p>Gestiona las reglas de clasificación automática almacenadas en la
 * tabla <code>criterio_clasificacion</code> de MySQL 8.0.</p>
 *
 * @author Juan Ignacio Segura
 * @version 1.0
 */
public class CriterioClasificacionDAO {

    private static final String SELECT_ACTIVOS =
        "SELECT cc.*, col.nombre AS nombre_columna, col.tipo_imputacion " +
        "FROM criterio_clasificacion cc " +
        "JOIN columna_contable col ON cc.id_columna_contable = col.id " +
        "WHERE cc.activo = TRUE " +
        "ORDER BY cc.prioridad ASC";

    private static final String INSERT =
        "INSERT INTO criterio_clasificacion " +
        "(patron_texto, regex, id_columna_contable, prioridad, activo) " +
        "VALUES (?, ?, ?, ?, ?)";

    private static final String UPDATE_ACTIVO =
        "UPDATE criterio_clasificacion SET activo = ? WHERE id = ?";

    private static final String UPDATE_PRIORIDAD =
        "UPDATE criterio_clasificacion SET prioridad = ? WHERE id = ?";

    // ── LISTAR ACTIVOS ────────────────────────────────────────────────────────

    /**
     * Retorna todos los criterios activos ordenados por prioridad ascendente.
     * Este es el conjunto de reglas utilizado por el motor de clasificación.
     *
     * @return lista ordenada de criterios activos
     * @throws SQLException si ocurre un error de base de datos
     */
    public List<CriterioClasificacion> listarActivos() throws SQLException {
        List<CriterioClasificacion> lista = new ArrayList<>();
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(SELECT_ACTIVOS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearCriterio(rs));
            }
        }
        return lista;
    }

    // ── INSERT ────────────────────────────────────────────────────────────────

    /**
     * Persiste un nuevo criterio de clasificación.
     *
     * @param criterio criterio a guardar
     * @return id generado, o -1 si falló
     * @throws SQLException si ocurre un error de base de datos
     */
    public int insertar(CriterioClasificacion criterio) throws SQLException {
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString (1, criterio.getPatronTexto());
            ps.setString (2, criterio.getRegex());
            ps.setInt    (3, criterio.getColumnaContable().getId());
            ps.setInt    (4, criterio.getPrioridad());
            ps.setBoolean(5, criterio.isActivo());

            int filas = ps.executeUpdate();
            if (filas > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        int id = keys.getInt(1);
                        criterio.setId(id);
                        return id;
                    }
                }
            }
        }
        return -1;
    }

    // ── UPDATE ACTIVO ─────────────────────────────────────────────────────────

    /**
     * Activa o desactiva un criterio de clasificación.
     *
     * @param idCriterio id del criterio
     * @param activo nuevo valor del flag activo
     * @throws SQLException si ocurre un error de base de datos
     */
    public void actualizarActivo(int idCriterio, boolean activo) throws SQLException {
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(UPDATE_ACTIVO)) {
            ps.setBoolean(1, activo);
            ps.setInt    (2, idCriterio);
            ps.executeUpdate();
        }
    }

    // ── MAPPING ───────────────────────────────────────────────────────────────

    private CriterioClasificacion mapearCriterio(ResultSet rs) throws SQLException {
        ColumnaContable col = new ColumnaContable();
        col.setId(rs.getInt("id_columna_contable"));
        col.setNombre(rs.getString("nombre_columna"));
        col.setTipoImputacion(
            ColumnaContable.TipoImputacion.valueOf(rs.getString("tipo_imputacion"))
        );

        CriterioClasificacion c = new CriterioClasificacion();
        c.setId(rs.getInt("id"));
        c.setPatronTexto(rs.getString("patron_texto"));
        c.setRegex(rs.getString("regex"));
        c.setColumnaContable(col);
        c.setPrioridad(rs.getInt("prioridad"));
        c.setActivo(rs.getBoolean("activo"));
        c.setFechaCreacion(rs.getTimestamp("fecha_creacion").toLocalDateTime());
        return c;
    }
}
