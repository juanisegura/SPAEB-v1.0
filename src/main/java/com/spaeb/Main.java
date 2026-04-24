package com.spaeb;

import com.spaeb.config.DatabaseConfig;
import com.spaeb.view.MainView;

import javax.swing.*;

/**
 * Punto de entrada principal del sistema SPAEB.
 *
 * <p><b>SPAEB</b> - Sistema de Procesamiento Automatizado de Extractos Bancarios</p>
 *
 * <p>Inicializa la conexión con la base de datos MySQL y lanza la
 * interfaz gráfica principal ({@link MainView}) en el hilo de eventos
 * de Swing (Event Dispatch Thread).</p>
 *
 * <p><b>Tecnologías:</b> Java 17 + MySQL 8.0 + JDBC + Swing</p>
 * <p><b>Metodología:</b> Proceso Unificado de Desarrollo (PUD)</p>
 * <p><b>Arquitectura:</b> MVC + 3 capas (Presentación / Negocio / Persistencia)</p>
 *
 * @author Juan Ignacio Segura
 * @version 1.0 — Iteración 1 (Prototipo Operacional)
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║  SPAEB v1.0 - Prototipo Operacional                 ║");
        System.out.println("║  Seminario de Práctica de Informática                ║");
        System.out.println("║  Universidad Siglo 21 — Juan Ignacio Segura          ║");
        System.out.println("╚══════════════════════════════════════════════════════╝");

        // Verificar conexión con la base de datos al iniciar
        try {
            DatabaseConfig.getInstance().getConnection();
            System.out.println("[SPAEB] Conexión con MySQL 8.0 establecida correctamente.");
        } catch (Exception e) {
            System.err.println("[SPAEB] ADVERTENCIA: No se pudo conectar a MySQL.");
            System.err.println("[SPAEB] Detalle: " + e.getMessage());
            System.err.println("[SPAEB] Iniciando en modo demo (sin persistencia).");
        }

        // Lanzar interfaz gráfica en el Event Dispatch Thread (Swing)
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new MainView().setVisible(true);
        });

        // Hook de cierre: liberar recursos de BD al salir
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            DatabaseConfig.getInstance().closeConnection();
            System.out.println("[SPAEB] Aplicación finalizada. Conexión BD cerrada.");
        }));
    }
}
