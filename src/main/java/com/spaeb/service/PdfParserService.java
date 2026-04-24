package com.spaeb.service;

import com.spaeb.model.EntidadBancaria;
import com.spaeb.model.Extracto;
import com.spaeb.model.Movimiento;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Servicio de parseo y extracción de datos desde extractos bancarios en PDF.
 *
 * <p><b>Módulo de Ingesta</b> del sistema SPAEB.</p>
 *
 * <p>En el prototipo operacional (Iteración 1 del PUD), este servicio simula
 * la extracción de datos de un extracto bancario. En iteraciones posteriores,
 * se integra con <b>Apache PDFBox</b> para procesar archivos PDF reales.</p>
 *
 * <p>La arquitectura está diseñada para que la incorporación de Apache PDFBox
 * requiera únicamente el reemplazo del método {@link #extraerTextoPdf(String)}
 * sin modificar la lógica de parseo ni el resto del sistema (alta mantenibilidad
 * y cumplimiento del principio Open/Closed de SOLID).</p>
 *
 * <p><b>Para integrar Apache PDFBox (Iteración 2+):</b>
 * <pre>
 *   // Dependencia Maven:
 *   // &lt;dependency&gt;
 *   //   &lt;groupId&gt;org.apache.pdfbox&lt;/groupId&gt;
 *   //   &lt;artifactId&gt;pdfbox&lt;/artifactId&gt;
 *   //   &lt;version&gt;3.0.1&lt;/version&gt;
 *   // &lt;/dependency&gt;
 *
 *   PDDocument doc = PDDocument.load(new File(pdfPath));
 *   PDFTextStripper stripper = new PDFTextStripper();
 *   String texto = stripper.getText(doc);
 *   doc.close();
 * </pre>
 * </p>
 *
 * @author Juan Ignacio Segura
 * @version 1.0
 */
public class PdfParserService {

    // Patrones de extracción para el formato de extracto BNA (plantilla base)
    private static final Pattern PATRON_CUENTA =
        Pattern.compile("(?i)(?:cuenta|cta)[:\\s]+([\\d\\-/]+)");
    private static final Pattern PATRON_SALDO_INICIAL =
        Pattern.compile("(?i)saldo\\s+inicial[:\\s]+([\\d.,]+)");
    private static final Pattern PATRON_SALDO_FINAL =
        Pattern.compile("(?i)saldo\\s+final[:\\s]+([\\d.,]+)");
    private static final Pattern PATRON_MOVIMIENTO =
        Pattern.compile(
            "(\\d{2}/\\d{2}/\\d{4})\\s+" +     // fecha dd/MM/yyyy
            "(.{5,80}?)\\s+" +                   // descripción (5-80 chars)
            "([+-]?[\\d.,]+)\\s+" +              // importe
            "([+-]?[\\d.,]+)"                    // saldo parcial
        );

    private static final DateTimeFormatter FORMATO_FECHA =
        DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // ── Método principal ────────────────────────────────────────────────────

    /**
     * Procesa un archivo PDF de extracto bancario y retorna un objeto
     * {@link Extracto} con todos sus movimientos extraídos.
     *
     * @param pdfPath        ruta absoluta al archivo PDF
     * @param entidad        entidad bancaria identificada (o seleccionada manualmente)
     * @param idUsuario      id del usuario que realiza la carga
     * @return Extracto con movimientos extraídos
     * @throws Exception si el parseo falla o el archivo no es legible
     */
    public Extracto procesarPdf(String pdfPath, EntidadBancaria entidad, int idUsuario)
            throws Exception {
        // En prototipo: simular extracción de texto
        // En producción: String texto = extraerTextoPdf(pdfPath);
        String texto = generarTextoSimulado(entidad.getCodigoParseo());

        return parsearTexto(texto, pdfPath, entidad, idUsuario);
    }

    // ── Parseo del texto extraído ────────────────────────────────────────────

    /**
     * Parsea el texto extraído del PDF y construye el objeto Extracto.
     *
     * @param texto   texto plano extraído del PDF
     * @param pdfPath ruta al archivo original
     * @param entidad entidad bancaria
     * @param idUsuario id del usuario
     * @return Extracto construido
     */
    public Extracto parsearTexto(String texto, String pdfPath,
                                  EntidadBancaria entidad, int idUsuario) {
        Extracto extracto = new Extracto();
        extracto.setEntidadBancaria(entidad);
        extracto.setArchivoPdfPath(pdfPath);
        extracto.setIdUsuarioProcesamiento(idUsuario);

        // Extraer número de cuenta
        Matcher mCuenta = PATRON_CUENTA.matcher(texto);
        extracto.setNumeroCuenta(mCuenta.find() ? mCuenta.group(1).trim() : "NO_DETECTADO");

        // Extraer saldo inicial
        Matcher mSaldoIni = PATRON_SALDO_INICIAL.matcher(texto);
        extracto.setSaldoInicial(mSaldoIni.find()
            ? parsearImporte(mSaldoIni.group(1)) : BigDecimal.ZERO);

        // Extraer saldo final
        Matcher mSaldoFin = PATRON_SALDO_FINAL.matcher(texto);
        extracto.setSaldoFinal(mSaldoFin.find()
            ? parsearImporte(mSaldoFin.group(1)) : BigDecimal.ZERO);

        // Fechas del período (aproximación)
        extracto.setFechaInicio(LocalDate.now().withDayOfMonth(1));
        extracto.setFechaFin(LocalDate.now());

        // Extraer movimientos
        List<Movimiento> movimientos = new ArrayList<>();
        Matcher mMov = PATRON_MOVIMIENTO.matcher(texto);
        while (mMov.find()) {
            try {
                LocalDate fecha      = LocalDate.parse(mMov.group(1).trim(), FORMATO_FECHA);
                String descripcion   = mMov.group(2).trim();
                BigDecimal importe   = parsearImporte(mMov.group(3));
                BigDecimal saldoParc = parsearImporte(mMov.group(4));

                Movimiento.Tipo tipo = mMov.group(3).startsWith("-")
                    ? Movimiento.Tipo.D
                    : Movimiento.Tipo.C;

                Movimiento mov = new Movimiento(0, fecha, descripcion,
                                                importe.abs(), tipo, saldoParc);
                movimientos.add(mov);
            } catch (Exception e) {
                System.err.println("[Parser] Línea no parseable: " + mMov.group(0));
            }
        }

        extracto.setMovimientos(movimientos);
        System.out.printf("[Parser] Extracto procesado: cuenta=%s, saldoIni=%.2f, " +
            "saldoFin=%.2f, movimientos=%d%n",
            extracto.getNumeroCuenta(),
            extracto.getSaldoInicial(),
            extracto.getSaldoFinal(),
            movimientos.size());

        return extracto;
    }

    // ── Utilidades ──────────────────────────────────────────────────────────

    /**
     * Convierte una cadena de importe (con puntos/comas) a BigDecimal.
     * Maneja formatos: "1.234,56" (Argentina) y "1234.56" (internacional).
     */
    private BigDecimal parsearImporte(String texto) {
        if (texto == null || texto.isBlank()) return BigDecimal.ZERO;
        // Eliminar signo para procesamiento
        String limpio = texto.trim().replace("+", "");
        // Formato argentino: 1.234,56 → quitar puntos de miles, reemplazar coma decimal
        if (limpio.contains(",")) {
            limpio = limpio.replace(".", "").replace(",", ".");
        }
        try {
            return new BigDecimal(limpio).abs();
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    /**
     * Simula el texto de un extracto bancario para el prototipo operacional.
     * <b>Este método es reemplazado por la integración con PDFBox en Iteración 2.</b>
     *
     * @param codigoParseo código identificador de la entidad bancaria
     * @return texto simulado con el formato de la entidad
     */
    private String generarTextoSimulado(String codigoParseo) {
        return """
            BANCO DE LA NACION ARGENTINA
            Cuenta: 0110599-000012345/6
            Período: 01/04/2026 al 30/04/2026
            Saldo inicial: 150.500,00
            
            01/04/2026  TRANSFERENCIA RECIBIDA EMPRESA SA          +25.000,00    175.500,00
            05/04/2026  DEBITO AUTOMATICO SERV.LUZ                  -3.500,00    172.000,00
            08/04/2026  COMISION MANTENIMIENTO CBU                    -250,00    171.750,00
            10/04/2026  PERCEPCION IIBB PCIA BS.AS                    -500,00    171.250,00
            12/04/2026  ACREDITACION TRF CLIENTE BETA             +18.000,00    189.250,00
            15/04/2026  DEBITO AUTOMATICO SEGURO AUTO               -1.200,00    188.050,00
            18/04/2026  RETENCION GANANCIAS 3ERA CATEGORIA          -2.000,00    186.050,00
            20/04/2026  TRANSFERENCIA RECIBIDA CLIENTE X            +5.000,00    191.050,00
            25/04/2026  CONSUMO TARJETA VISA                        -8.000,00    183.050,00
            28/04/2026  GASTOS ADMINISTRACION CUENTA                  -150,00    182.900,00
            
            Saldo final: 182.900,00
            """;
    }
}
