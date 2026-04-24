package com.spaeb.dao;

import com.spaeb.config.DatabaseConfig;
import com.spaeb.model.Extracto;
import com.spaeb.model.EntidadBancaria;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) para la entidad {@link Extracto}.
 *
 * <p>Gestiona el acceso a la tabla <code>extracto</code> en MySQL 8.0
 * mediante JDBC. Implementa operaciones CRUD y consultas específicas
 * del negocio.</p>
 *
 * <p>Se aplica el patrón DAO para separar la lógica de acceso a datos
 * de la lógica de negocio (arquitectura MVC / 3 capas).</p>
 *
 * @author Juan Ignacio Segura
 * @version 1.0
 */
public class ExtractoDAO {

    private static final String INSERT =
        "INSERT INTO extracto (id_entidad, numero_cuenta, fecha_inicio, fecha_fin, " +
        "saldo_inicial, saldo_final, archivo_pdf_path, usuario_procesamiento, estado) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SELECT_BY_ID =
        "SELECT e.*, eb.nombre AS nombre_entidad, eb.codigo_parseo " +
        "FROM extracto e " +
        "JOIN entidad_bancaria eb ON e.id_entidad = eb.id " +
        "WHERE e.id = ?";

    private static final String SELECT_ALL =
        "SELECT e.*, eb.nombre AS nombre_entidad, eb.codigo_parseo " +
        "FROM extracto e " +
        "JOIN entidad_bancaria eb ON e.id_entidad = eb.id " +
        "ORDER BY e.fecha_procesamiento DESC";

    private static final String UPDATE_ESTADO =
        "UPDATE extracto SET estado = ? WHERE id = ?";

    // ── INSERT ──────────────────────────────────────────────────────────────

    /**
     * Persiste un nuevo extracto en la base de datos.
     *
     * @param extracto extracto a guardar
     * @return id generado por MySQL, o -1 si falló
     * @throws SQLException si ocurre un error de base de datos
     */
    public int insertar(Extracto extracto) throws SQLException {
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt   (1, extracto.getEntidadBancaria().getId());
            ps.setString(2, extracto.getNumeroCuenta());
            ps.setDate  (3, Date.valueOf(extracto.getFechaInicio()));
            ps.setDate  (4, Date.valueOf(extracto.getFechaFin()));
            ps.setBigDecimal(5, extracto.getSaldoInicial());
            ps.setBigDecimal(6, extracto.getSaldoFinal());
            ps.setString(7, extracto.getArchivoPdfPath());
            ps.setInt   (8, extracto.getIdUsuarioProcesamiento());
            ps.setString(9, extracto.getEstado().name());

            int filas = ps.executeUpdate();
            if (filas > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        int id = keys.getInt(1);
                        extracto.setId(id);
                        return id;
                    }
                }
            }
        }
        return -1;
    }

    // ── SELECT BY ID ────────────────────────────────────────────────────────

    /**
     * Busca un extracto por su identificador.
     *
     * @param id identificador del extracto
     * @return Extracto encontrado, o null si no existe
     * @throws SQLException si ocurre un error de base de datos
     */
    public Extracto buscarPorId(int id) throws SQLException {
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearExtracto(rs);
                }
            }
        }
        return null;
    }

    // ── SELECT ALL ──────────────────────────────────────────────────────────

    /**
     * Retorna todos los extractos ordenados por fecha de procesamiento.
     *
     * @return lista de extractos
     * @throws SQLException si ocurre un error de base de datos
     */
    public List<Extracto> listarTodos() throws SQLException {
        List<Extracto> lista = new ArrayList<>();
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearExtracto(rs));
            }
        }
        return lista;
    }

    // ── UPDATE ESTADO ────────────────────────────────────────────────────────

    /**
     * Actualiza el estado de un extracto.
     *
     * @param idExtracto id del extracto
     * @param nuevoEstado nuevo estado a asignar
     * @throws SQLException si ocurre un error de base de datos
     */
    public void actualizarEstado(int idExtracto, Extracto.Estado nuevoEstado) throws SQLException {
        Connection conn = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(UPDATE_ESTADO)) {
            ps.setString(1, nuevoEstado.name());
            ps.setInt   (2, idExtracto);
            ps.executeUpdate();
        }
    }

    // ── MAPPING ──────────────────────────────────────────────────────────────

    /**
     * Mapea una fila del ResultSet a un objeto Extracto.
     */
    private Extracto mapearExtracto(ResultSet rs) throws SQLException {
        EntidadBancaria entidad = new EntidadBancaria();
        entidad.setId(rs.getInt("id_entidad"));
        entidad.setNombre(rs.getString("nombre_entidad"));
        entidad.setCodigoParseo(rs.getString("codigo_parseo"));

        Extracto e = new Extracto();
        e.setId(rs.getInt("id"));
        e.setEntidadBancaria(entidad);
        e.setNumeroCuenta(rs.getString("numero_cuenta"));
        e.setFechaInicio(rs.getDate("fecha_inicio").toLocalDate());
        e.setFechaFin(rs.getDate("fecha_fin").toLocalDate());
        e.setSaldoInicial(rs.getBigDecimal("saldo_inicial"));
        e.setSaldoFinal(rs.getBigDecimal("saldo_final"));
        e.setFechaProcesamiento(rs.getTimestamp("fecha_procesamiento").toLocalDateTime());
        e.setArchivoPdfPath(rs.getString("archivo_pdf_path"));
        e.setIdUsuarioProcesamiento(rs.getInt("usuario_procesamiento"));
        e.setEstado(Extracto.Estado.valueOf(rs.getString("estado")));
        return e;
    }
}
