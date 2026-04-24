package com.spaeb.view;

import com.spaeb.controller.ConciliacionController;
import com.spaeb.controller.ExtractoController;
import com.spaeb.model.*;
import com.spaeb.service.ConciliacionService.ResultadoConciliacion;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * Vista principal del sistema SPAEB.
 *
 * <p>Implementa la <b>Capa de Presentación</b> del patrón MVC utilizando
 * Java Swing. Proporciona la interfaz de usuario para los casos de uso
 * principales: carga, clasificación, conciliación y consulta de extractos.</p>
 *
 * <p>La ventana se organiza en un {@link JTabbedPane} con pestañas para
 * cada funcionalidad principal del sistema.</p>
 *
 * @author Juan Ignacio Segura
 * @version 1.0
 */
public class MainView extends JFrame {

    // ── Controladores (MVC) ─────────────────────────────────────────────────
    private final ExtractoController    extractoController;
    private final ConciliacionController conciliacionController;

    // ── Componentes de UI ───────────────────────────────────────────────────
    private JTabbedPane tabbedPane;
    private JTable      tablaExtractos;
    private JTable      tablaMovimientos;
    private JLabel      lblEstadoConciliacion;
    private JTextArea   txtResultadoConciliacion;

    // Datos del usuario autenticado (prototipo)
    private final int idUsuarioActual = 1;

    // ── Constructor ────────────────────────────────────────────────────────
    public MainView() {
        this.extractoController     = new ExtractoController();
        this.conciliacionController = new ConciliacionController();
        inicializarUI();
    }

    // ── Inicialización de la UI ─────────────────────────────────────────────

    private void inicializarUI() {
        setTitle("SPAEB - Sistema de Procesamiento Automatizado de Extractos Bancarios v1.0");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Barra de menú
        setJMenuBar(crearMenuBar());

        // Panel de cabecera
        add(crearPanelCabecera(), BorderLayout.NORTH);

        // Panel central con pestañas
        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("📂 Extractos",    crearPanelExtractos());
        tabbedPane.addTab("🗂 Movimientos",   crearPanelMovimientos());
        tabbedPane.addTab("✅ Conciliación",  crearPanelConciliacion());
        add(tabbedPane, BorderLayout.CENTER);

        // Barra de estado inferior
        add(crearBarraEstado(), BorderLayout.SOUTH);

        // Cargar datos iniciales
        cargarExtractos();
    }

    // ── Panel de cabecera ───────────────────────────────────────────────────

    private JPanel crearPanelCabecera() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(0, 102, 51));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel titulo = new JLabel("SPAEB — Sistema de Procesamiento Automatizado de Extractos Bancarios");
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("Calibri", Font.BOLD, 16));

        JLabel usuario = new JLabel("Usuario: Analista Contable  |  Iteración 1 - PUD");
        usuario.setForeground(new Color(200, 255, 200));
        usuario.setFont(new Font("Calibri", Font.PLAIN, 12));

        panel.add(titulo, BorderLayout.WEST);
        panel.add(usuario, BorderLayout.EAST);
        return panel;
    }

    // ── Panel: Extractos ────────────────────────────────────────────────────

    private JPanel crearPanelExtractos() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Barra de herramientas
        JToolBar toolbar = new JToolBar();
        toolbar.setFloatable(false);

        JButton btnCargar = new JButton("📂 Cargar Extracto PDF");
        btnCargar.addActionListener(this::accionCargarExtracto);
        toolbar.add(btnCargar);
        toolbar.addSeparator();

        JButton btnActualizar = new JButton("🔄 Actualizar");
        btnActualizar.addActionListener(e -> cargarExtractos());
        toolbar.add(btnActualizar);

        panel.add(toolbar, BorderLayout.NORTH);

        // Tabla de extractos
        String[] columnas = {"ID", "Entidad", "Cuenta", "Período", "Saldo Inicial", "Saldo Final", "Estado", "Fecha Proceso"};
        tablaExtractos = new JTable(new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        });
        tablaExtractos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaExtractos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) cargarMovimientosSeleccionados();
        });

        JScrollPane scroll = new JScrollPane(tablaExtractos);
        panel.add(scroll, BorderLayout.CENTER);

        // Panel de acciones sobre el extracto seleccionado
        JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnConciliar = new JButton("✅ Ejecutar Conciliación");
        btnConciliar.addActionListener(this::accionConciliar);
        panelAcciones.add(btnConciliar);
        panel.add(panelAcciones, BorderLayout.SOUTH);

        return panel;
    }

    // ── Panel: Movimientos ──────────────────────────────────────────────────

    private JPanel crearPanelMovimientos() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel lbl = new JLabel("Movimientos del extracto seleccionado:");
        lbl.setFont(new Font("Calibri", Font.BOLD, 13));
        panel.add(lbl, BorderLayout.NORTH);

        String[] columnas = {"ID", "Fecha", "Descripción", "Tipo", "Importe", "Columna Contable", "Manual"};
        tablaMovimientos = new JTable(new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        });

        JScrollPane scroll = new JScrollPane(tablaMovimientos);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    // ── Panel: Conciliación ─────────────────────────────────────────────────

    private JPanel crearPanelConciliacion() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        lblEstadoConciliacion = new JLabel("Seleccione un extracto y ejecute la conciliación.");
        lblEstadoConciliacion.setFont(new Font("Calibri", Font.BOLD, 14));
        panel.add(lblEstadoConciliacion, BorderLayout.NORTH);

        txtResultadoConciliacion = new JTextArea();
        txtResultadoConciliacion.setEditable(false);
        txtResultadoConciliacion.setFont(new Font("Courier New", Font.PLAIN, 12));
        txtResultadoConciliacion.setBorder(BorderFactory.createEtchedBorder());
        panel.add(new JScrollPane(txtResultadoConciliacion), BorderLayout.CENTER);

        return panel;
    }

    // ── Barra de estado ─────────────────────────────────────────────────────

    private JPanel crearBarraEstado() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createLoweredBevelBorder());
        panel.add(new JLabel("SPAEB v1.0 | Prototipo Operacional — Iteración 1 PUD | Java 17 + MySQL 8.0"));
        return panel;
    }

    // ── Menú ─────────────────────────────────────────────────────────────────

    private JMenuBar crearMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu menuArchivo = new JMenu("Archivo");
        JMenuItem miCargar = new JMenuItem("Cargar Extracto...");
        miCargar.addActionListener(this::accionCargarExtracto);
        menuArchivo.add(miCargar);
        menuArchivo.addSeparator();
        JMenuItem miSalir = new JMenuItem("Salir");
        miSalir.addActionListener(e -> System.exit(0));
        menuArchivo.add(miSalir);

        JMenu menuAyuda = new JMenu("Ayuda");
        JMenuItem miAcerca = new JMenuItem("Acerca de SPAEB...");
        miAcerca.addActionListener(e -> JOptionPane.showMessageDialog(this,
            "SPAEB - Sistema de Procesamiento Automatizado de Extractos Bancarios\n" +
            "Versión: 1.0 (Prototipo Operacional - Iteración 1 PUD)\n" +
            "Tecnologías: Java 17 + MySQL 8.0 + Swing\n" +
            "Autor: Juan Ignacio Segura\n" +
            "Seminario de Práctica de Informática - Universidad Siglo 21",
            "Acerca de SPAEB", JOptionPane.INFORMATION_MESSAGE));
        menuAyuda.add(miAcerca);

        menuBar.add(menuArchivo);
        menuBar.add(menuAyuda);
        return menuBar;
    }

    // ── Acciones ─────────────────────────────────────────────────────────────

    private void accionCargarExtracto(ActionEvent e) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Seleccionar extracto bancario (PDF)");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PDF", "pdf"));

        int resultado = fileChooser.showOpenDialog(this);
        if (resultado == JFileChooser.APPROVE_OPTION) {
            String pdfPath = fileChooser.getSelectedFile().getAbsolutePath();

            // En prototipo: entidad fija BNA (en producción: detectar automáticamente)
            EntidadBancaria entidad = new EntidadBancaria(1, "Banco Nación Argentina", "BNA", "", true);

            SwingWorker<Extracto, Void> worker = new SwingWorker<>() {
                @Override protected Extracto doInBackground() throws Exception {
                    return extractoController.cargarExtracto(pdfPath, entidad, idUsuarioActual);
                }
                @Override protected void done() {
                    try {
                        Extracto ext = get();
                        cargarExtractos();
                        JOptionPane.showMessageDialog(MainView.this,
                            "Extracto cargado exitosamente.\n" +
                            "Cuenta: " + ext.getNumeroCuenta() + "\n" +
                            "Movimientos: " + ext.getMovimientos().size() + "\n" +
                            "Estado: " + ext.getEstado(),
                            "Carga completada", JOptionPane.INFORMATION_MESSAGE);
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(MainView.this,
                            "Error al cargar extracto: " + ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            worker.execute();
        }
    }

    private void accionConciliar(ActionEvent e) {
        int filaSeleccionada = tablaExtractos.getSelectedRow();
        if (filaSeleccionada < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un extracto de la tabla.",
                "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int idExtracto = (int) tablaExtractos.getValueAt(filaSeleccionada, 0);

        SwingWorker<ResultadoConciliacion, Void> worker = new SwingWorker<>() {
            @Override protected ResultadoConciliacion doInBackground() throws Exception {
                return conciliacionController.ejecutarConciliacion(idExtracto, idUsuarioActual);
            }
            @Override protected void done() {
                try {
                    ResultadoConciliacion resultado = get();
                    mostrarResultadoConciliacion(resultado);
                    cargarExtractos();
                    tabbedPane.setSelectedIndex(2);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(MainView.this,
                        "Error en conciliación: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    // ── Carga de datos en tablas ─────────────────────────────────────────────

    private void cargarExtractos() {
        DefaultTableModel modelo = (DefaultTableModel) tablaExtractos.getModel();
        modelo.setRowCount(0);
        try {
            List<Extracto> extractos = extractoController.listarExtractos();
            for (Extracto ext : extractos) {
                modelo.addRow(new Object[]{
                    ext.getId(),
                    ext.getEntidadBancaria().getNombre(),
                    ext.getNumeroCuenta(),
                    ext.getFechaInicio() + " / " + ext.getFechaFin(),
                    "$ " + ext.getSaldoInicial(),
                    "$ " + ext.getSaldoFinal(),
                    ext.getEstado().name(),
                    ext.getFechaProcesamiento()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "Error al cargar extractos: " + ex.getMessage(),
                "Error de BD", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarMovimientosSeleccionados() {
        int fila = tablaExtractos.getSelectedRow();
        if (fila < 0) return;
        int idExtracto = (int) tablaExtractos.getValueAt(fila, 0);

        DefaultTableModel modelo = (DefaultTableModel) tablaMovimientos.getModel();
        modelo.setRowCount(0);
        try {
            List<Movimiento> movimientos = extractoController.obtenerMovimientos(idExtracto);
            for (Movimiento m : movimientos) {
                modelo.addRow(new Object[]{
                    m.getId(),
                    m.getFecha(),
                    m.getDescripcion(),
                    m.getTipo().name(),
                    "$ " + m.getImporte(),
                    m.getColumnaContable() != null
                        ? m.getColumnaContable().getNombre()
                        : "⚠ SIN CLASIFICAR",
                    m.isClasificacionManual() ? "Sí" : "No"
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "Error al cargar movimientos: " + ex.getMessage(),
                "Error de BD", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void mostrarResultadoConciliacion(ResultadoConciliacion resultado) {
        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════════════════════════════════════════\n");
        sb.append("  RESULTADO DE CONCILIACIÓN BANCARIA — SPAEB v1.0\n");
        sb.append("═══════════════════════════════════════════════════════════\n\n");
        sb.append(String.format("  Entidad:         %s%n", resultado.getExtracto().getEntidadBancaria().getNombre()));
        sb.append(String.format("  Cuenta:          %s%n", resultado.getExtracto().getNumeroCuenta()));
        sb.append(String.format("  Saldo Inicial:   $ %.2f%n", resultado.getExtracto().getSaldoInicial()));
        sb.append(String.format("  Saldo Calculado: $ %.2f%n", resultado.getSaldoCalculado()));
        sb.append(String.format("  Saldo Final PDF: $ %.2f%n", resultado.getExtracto().getSaldoFinal()));
        sb.append(String.format("  Diferencia:      $ %.2f%n", resultado.getDiferencia()));
        sb.append(String.format("  Estado:          %s%n%n", resultado.getEstado()));

        sb.append("───────────────────────────────────────────────────────────\n");
        sb.append("  TOTALES POR COLUMNA CONTABLE\n");
        sb.append("───────────────────────────────────────────────────────────\n");
        for (Map.Entry<String, BigDecimal> entry : resultado.getTotalesPorColumna().entrySet()) {
            sb.append(String.format("  %-35s $ %10.2f%n", entry.getKey(), entry.getValue()));
        }
        sb.append("═══════════════════════════════════════════════════════════\n");

        txtResultadoConciliacion.setText(sb.toString());

        if (resultado.isConciliado()) {
            lblEstadoConciliacion.setText("✅ CONCILIADO — La conciliación fue exitosa.");
            lblEstadoConciliacion.setForeground(new Color(0, 128, 0));
        } else {
            lblEstadoConciliacion.setText("⚠ CONCILIADO CON DIFERENCIAS — Revisar movimientos.");
            lblEstadoConciliacion.setForeground(new Color(200, 50, 0));
        }
    }

    // ── Punto de entrada ────────────────────────────────────────────────────

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new MainView().setVisible(true);
        });
    }
}
