package com.spaeb.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Clase de configuración y gestión de conexión a la base de datos MySQL.
 * Implementa el patrón Singleton para garantizar una única instancia de conexión.
 *
 * <p>Tecnología: MySQL 8.0 + JDBC</p>
 * <p>Proyecto: SPAEB - Seminario de Práctica de Informática</p>
 *
 * @author Juan Ignacio Segura
 * @version 1.0
 */
public class DatabaseConfig {

    // ── Parámetros de conexión ──────────────────────────────────────────────
    private static final String HOST     = "localhost";
    private static final String PORT     = "3306";
    private static final String DATABASE = "spaeb_db";
    private static final String USER     = "root";
    private static final String PASSWORD = "";  // xampp (sin contraseña por defecto)

    private static final String URL =
        "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE
        + "?useSSL=false"
        + "&allowPublicKeyRetrieval=true"
        + "&serverTimezone=America/Argentina/Buenos_Aires"
        + "&characterEncoding=UTF-8";

    // ── Singleton ───────────────────────────────────────────────────────────
    private static DatabaseConfig instance;
    private Connection connection;

    private DatabaseConfig() {}

    /**
     * Retorna la instancia única de DatabaseConfig (Singleton).
     *
     * @return instancia de DatabaseConfig
     */
    public static DatabaseConfig getInstance() {
        if (instance == null) {
            instance = new DatabaseConfig();
        }
        return instance;
    }

    /**
     * Obtiene la conexión activa a la base de datos.
     * Si la conexión está cerrada o es nula, la re-establece.
     *
     * @return Connection objeto de conexión JDBC
     * @throws SQLException si no puede establecerse la conexión
     */
    public Connection getConnection() throws SQLException {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("[DB] Conexión establecida con: " + DATABASE);
            }
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL no encontrado. Verificar mysql-connector-j en el classpath.", e);
        }
        return connection;
    }

    /**
     * Cierra la conexión activa si existe.
     */
    public void closeConnection() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                    System.out.println("[DB] Conexión cerrada.");
                }
            } catch (SQLException e) {
                System.err.println("[DB] Error al cerrar conexión: " + e.getMessage());
            }
        }
    }

    /**
     * Inicia una transacción desactivando el auto-commit.
     *
     * @throws SQLException si falla el inicio de la transacción
     */
    public void beginTransaction() throws SQLException {
        getConnection().setAutoCommit(false);
    }

    /**
     * Confirma (commit) la transacción activa.
     *
     * @throws SQLException si falla el commit
     */
    public void commit() throws SQLException {
        getConnection().commit();
        getConnection().setAutoCommit(true);
    }

    /**
     * Revierte (rollback) la transacción activa en caso de error.
     */
    public void rollback() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.rollback();
                connection.setAutoCommit(true);
                System.err.println("[DB] Transacción revertida (rollback).");
            }
        } catch (SQLException e) {
            System.err.println("[DB] Error en rollback: " + e.getMessage());
        }
    }
}
