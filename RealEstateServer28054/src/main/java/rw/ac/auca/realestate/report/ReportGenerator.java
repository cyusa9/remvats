package rw.ac.auca.realestate.report;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import rw.ac.auca.realestate.entity.Property;
import rw.ac.auca.realestate.entity.Valuation;

import java.io.ByteArrayOutputStream;
import java.io.StringWriter;
import java.time.LocalDate;
import java.util.List;
import java.util.OptionalDouble;

public class ReportGenerator {

    // Brand colour: RRH navy blue
    private static final DeviceRgb NAVY = new DeviceRgb(31, 78, 121);
    private static final DeviceRgb LIGHT_BLUE = new DeviceRgb(213, 232, 240);
    private static final DeviceRgb GRAY = new DeviceRgb(245, 245, 245);

    private ReportGenerator() {}

    // ─── PDF Report ────────────────────────────────────────────────────────

    /**
     * Generates a valuation history PDF for a single property.
     * Returns byte[] ready to send over RMI.
     */
    public static byte[] generateValuationPDF(Property property, List<Valuation> valuations) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        try (PdfDocument pdfDoc = new PdfDocument(new PdfWriter(baos));
             Document doc = new Document(pdfDoc)) {

            // ── Header ──────────────────────────────────────────────
            Paragraph header = new Paragraph("RWANDA REALTY HUB")
                .setFontSize(10)
                .setFontColor(ColorConstants.GRAY)
                .setTextAlignment(TextAlignment.CENTER);
            doc.add(header);

            Paragraph title = new Paragraph("Property Valuation Report")
                .setFontSize(20)
                .setBold()
                .setFontColor(NAVY)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(4);
            doc.add(title);

            Paragraph genDate = new Paragraph("Generated: " + LocalDate.now())
                .setFontSize(9)
                .setFontColor(ColorConstants.GRAY)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(16);
            doc.add(genDate);

            // ── Property Summary Table ────────────────────────────
            doc.add(new Paragraph("Property Details")
                .setFontSize(13).setBold().setFontColor(NAVY).setMarginBottom(4));

            Table summaryTable = new Table(UnitValue.createPercentArray(new float[]{40, 60}))
                .setWidth(UnitValue.createPercentValue(100));

            addSummaryRow(summaryTable, "Address", property.getAddress(), true);
            addSummaryRow(summaryTable, "City / District",
                property.getCity() + (property.getDistrict() != null ? " / " + property.getDistrict() : ""), false);
            addSummaryRow(summaryTable, "Type", property.getPropertyType(), true);
            addSummaryRow(summaryTable, "Area", property.getAreaM2() + " m²", false);
            addSummaryRow(summaryTable, "Bedrooms",
                property.getBedrooms() != null ? String.valueOf(property.getBedrooms()) : "N/A", true);
            addSummaryRow(summaryTable, "Status", property.getStatus(), false);
            addSummaryRow(summaryTable, "Listed Date", property.getListedDate().toString(), true);
            doc.add(summaryTable);
            doc.add(new Paragraph("").setMarginBottom(12));

            // ── Valuation History Table ───────────────────────────
            doc.add(new Paragraph("Valuation History")
                .setFontSize(13).setBold().setFontColor(NAVY).setMarginBottom(4));

            if (valuations.isEmpty()) {
                doc.add(new Paragraph("No valuations recorded for this property.")
                    .setFontColor(ColorConstants.GRAY).setItalic());
            } else {
                Table valTable = new Table(UnitValue.createPercentArray(new float[]{18, 22, 20, 20, 20}))
                    .setWidth(UnitValue.createPercentValue(100));

                // Header row
                String[] headers = {"Date", "Agent", "Method", "Price (RWF)", "Market"};
                for (String h : headers) {
                    valTable.addHeaderCell(new Cell()
                        .add(new Paragraph(h).setBold().setFontColor(ColorConstants.WHITE))
                        .setBackgroundColor(NAVY)
                        .setPadding(5));
                }

                // Data rows
                boolean alt = false;
                for (Valuation v : valuations) {
                    com.itextpdf.kernel.colors.Color bg = alt ? LIGHT_BLUE : ColorConstants.WHITE;
                    valTable.addCell(styledCell(v.getValuationDate().toString(), bg));
                    valTable.addCell(styledCell(v.getAgent().getFullName(), bg));
                    valTable.addCell(styledCell(v.getMethod() != null ? v.getMethod() : "-", bg));
                    valTable.addCell(styledCell(String.format("%,.0f", v.getEstimatedPrice()), bg));
                    valTable.addCell(styledCell(v.getMarketCondition() != null ? v.getMarketCondition() : "-", bg));
                    alt = !alt;
                }
                doc.add(valTable);

                // ── Statistics Block ──────────────────────────────
                doc.add(new Paragraph("").setMarginBottom(12));
                doc.add(new Paragraph("Statistics")
                    .setFontSize(13).setBold().setFontColor(NAVY).setMarginBottom(4));

                OptionalDouble avg = valuations.stream()
                    .mapToDouble(Valuation::getEstimatedPrice).average();
                double min = valuations.stream()
                    .mapToDouble(Valuation::getEstimatedPrice).min().orElse(0);
                double max = valuations.stream()
                    .mapToDouble(Valuation::getEstimatedPrice).max().orElse(0);

                Table statsTable = new Table(UnitValue.createPercentArray(new float[]{40, 60}))
                    .setWidth(UnitValue.createPercentValue(60));
                addSummaryRow(statsTable, "Average Price",
                    "RWF " + String.format("%,.0f", avg.orElse(0)), true);
                addSummaryRow(statsTable, "Highest Valuation",
                    "RWF " + String.format("%,.0f", max), false);
                addSummaryRow(statsTable, "Lowest Valuation",
                    "RWF " + String.format("%,.0f", min), true);
                addSummaryRow(statsTable, "Total Valuations",
                    String.valueOf(valuations.size()), false);
                doc.add(statsTable);
            }

            // ── Footer ───────────────────────────────────────────
            doc.add(new Paragraph("\nCONFIDENTIAL — Rwanda Realty Hub  |  Page 1")
                .setFontSize(8)
                .setFontColor(ColorConstants.GRAY)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginTop(20));

        } catch (Exception e) {
            System.err.println("[ReportGenerator] PDF error: " + e.getMessage());
            return new byte[0];
        }

        return baos.toByteArray();
    }

    private static void addSummaryRow(Table table, String label, String value, boolean shaded) {
        com.itextpdf.kernel.colors.Color bg = shaded ? GRAY : ColorConstants.WHITE;
        table.addCell(new Cell().add(new Paragraph(label).setBold()).setBackgroundColor(bg).setPadding(4));
        table.addCell(new Cell().add(new Paragraph(value)).setBackgroundColor(bg).setPadding(4));
    }

    private static Cell styledCell(String text, com.itextpdf.kernel.colors.Color bg) {
        return new Cell().add(new Paragraph(text)).setBackgroundColor(bg).setPadding(4);
    }

    // ─── CSV Export ────────────────────────────────────────────────────────

    /**
     * Exports all valuations as CSV bytes.
     */
    public static byte[] generateValuationsCSV(List<Valuation> valuations) {
        StringWriter sw = new StringWriter();
        String[] CSV_HEADERS = {
            "id", "property_address", "city", "agent_name",
            "estimated_price", "currency", "method",
            "valuation_date", "market_condition", "notes"
        };

        try (CSVPrinter printer = new CSVPrinter(sw,
                CSVFormat.DEFAULT.builder().setHeader(CSV_HEADERS).build())) {

            for (Valuation v : valuations) {
                printer.printRecord(
                    v.getId(),
                    v.getProperty() != null ? v.getProperty().getAddress() : "",
                    v.getProperty() != null ? v.getProperty().getCity() : "",
                    v.getAgent() != null ? v.getAgent().getFullName() : "",
                    v.getEstimatedPrice(),
                    v.getCurrency(),
                    v.getMethod(),
                    v.getValuationDate(),
                    v.getMarketCondition(),
                    v.getNotes()
                );
            }
        } catch (Exception e) {
            System.err.println("[ReportGenerator] CSV error: " + e.getMessage());
            return new byte[0];
        }

        return sw.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
    }
}
