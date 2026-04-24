package com.spaeb.dao;

import com.spaeb.config.DatabaseConfig;
import com.spaeb.model.Conciliacion;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para la entidad {@link Conciliacion}.
 *
 * <p>Persiste y consulta registros de conciliación en la tabla
 * <code>conciliacion</code> de MySQL 8.0.</p>
 *
 * @author Juan Ignacio Segura
 * @version 1.0
 */
public class ConciliacionDAO {

    private static final String INSERT =
        "INSERT INTO conciliacion " +
        "(id_extracto, saldo_calculado, diferencia, usuario, estado, observaciones) " +
        "VALUES (?, ?, ?, ?, ?, ?)";

    private static final String SELECT_BY_EXTRACTO =
        "SELECT * FROM conciliacion WHERE id_extracto = ?";

    private static final String SELECT_ALL =
        "SELECT * FROM conciliacion ORDER BY fecha_conciliacion DESC";

    // ── INSERT ────────────────────────────────────────────────────────────────

    /**
     * Persiste el resultado de una conciliación.
     *
     * @param conciliacion objeto con los datos del resultado
     * @return id generado, o -1 si falló
     * @throws SQLException si ocurre un error de base de datos
     */
    public int insertar(Conciliacion conciliacion) throws SQLException {
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt       (1, conciliacion.getIdExtracto());
            ps.setBigDecimal(2, conciliacion.getSaldoCalculado());
            ps.setBigDecimal(3, conciliacion.getDiferencia());
            ps.setInt       (4, conciliacion.getIdUsuario());
            ps.setString    (5, conciliacion.getEstado().name());
            ps.setString    (6, conciliacion.getObservaciones());

            int filas = ps.executeUpdate();
            if (filas > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        int id = keys.getInt(1);
                        conciliacion.setId(id);
                        return id;
                    }
                }
            }
        }
        return -1;
    }

    // ── SELECT BY EXTRACTO ────────────────────────────────────────────────────

    /**
     * Busca la conciliación asociada a un extracto.
     *
     * @param idExtracto id del extracto
     * @return Conciliacion encontrada, o null
     * @throws SQLException si ocurre un error de base de datos
     */
    public Conciliacion buscarPorExtracto(int idExtracto) throws SQLException {
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(SELECT_BY_EXTRACTO)) {
            ps.setInt(1, idExtracto);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapearConciliacion(rs);
            }
        }
        return null;
    }

    // ── SELECT ALL ────────────────────────────────────────────────────────────

    /**
     * Retorna el historial completo de conciliaciones.
     *
     * @return lista de conciliaciones
     * @throws SQLException si ocurre un error de base de datos
     */
    public List<Conciliacion> listarTodas() throws SQLException {
        List<Conciliacion> lista = new ArrayList<>();
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapearConciliacion(rs));
        }
        return lista;
    }

    // ── MAPPING ───────────────────────────────────────────────────────────────

    private Conciliacion mapearConciliacion(ResultSet rs) throws SQLException {
        Conciliacion c = new Conciliacion();
        c.setId(rs.getInt("id"));
        c.setIdExtracto(rs.getInt("id_extracto"));
        c.setSaldoCalculado(rs.getBigDecimal("saldo_calculado"));
        c.setDiferencia(rs.getBigDecimal("diferencia"));
        c.setFechaConciliacion(rs.getTimestamp("fecha_conciliacion").toLocalDateTime());
        c.setIdUsuario(rs.getInt("usuario"));
        c.setEstado(Conciliacion.Estado.valueOf(rs.getString("estado")));
        c.setObservaciones(rs.getString("observaciones"));
        return c;
    }
}
