package rw.ac.auca.realestate.controller;

import rw.ac.auca.realestate.client.CurrentSession;
import rw.ac.auca.realestate.client.RMIClientFactory;
import rw.ac.auca.realestate.entity.Valuation;

import javax.swing.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.List;

public class ValuationController {

    public List<Valuation> loadAll() {
        try {
            CurrentSession session = CurrentSession.getInstance();
            // AGENT sees only their own valuations
            if (session.isAgent() && session.getAgentId() != null) {
                return RMIClientFactory.getValuationService()
                    .getValuationsByAgent(session.getAgentId());
            }
            // ADMIN sees all
            return RMIClientFactory.getValuationService().getAllValuations();
        } catch (Exception e) {
            showError("Could not load valuations: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public Valuation findById(long id) {
        try {
            return RMIClientFactory.getValuationService().getValuationsByProperty(id)
                .stream().findFirst().orElse(null);
        } catch (Exception e) {
            return null;
        }
    }

    public boolean add(Valuation valuation) {
        try {
            boolean ok = RMIClientFactory.getValuationService().addValuation(valuation);
            if (ok) showInfo("Valuation saved successfully.");
            else    showError("Save failed. Check validation rules.");
            return ok;
        } catch (Exception e) {
            showError("Server error: " + e.getMessage());
            return false;
        }
    }

    public boolean delete(long id) {
        try {
            boolean ok = RMIClientFactory.getValuationService().deleteValuation(id);
            if (ok) showInfo("Valuation deleted.");
            else    showError("Delete failed.");
            return ok;
        } catch (Exception e) {
            showError("Server error: " + e.getMessage());
            return false;
        }
    }

    /** Export PDF for a specific property's valuations. Saves to Downloads and opens. */
    public void exportPDF(long propertyId) {
        try {
            byte[] pdfBytes = RMIClientFactory.getValuationService().exportValuationReportPDF(propertyId);
            if (pdfBytes == null || pdfBytes.length == 0) {
                showError("No data available for this property.");
                return;
            }
            String filename = System.getProperty("user.home")
                + "/Downloads/valuation_report_" + propertyId + ".pdf";
            java.nio.file.Path path = Paths.get(filename);
            Files.write(path, pdfBytes);
            showInfo("Report saved to:\n" + filename);
            if (java.awt.Desktop.isDesktopSupported()) {
                java.awt.Desktop.getDesktop().open(path.toFile());
            }
        } catch (Exception e) {
            showError("Export error: " + e.getMessage());
        }
    }

    /** Export CSV for all valuations. Saves to Downloads. */
    public void exportCSV() {
        try {
            byte[] csvBytes = RMIClientFactory.getValuationService().exportAllValuationsCSV();
            if (csvBytes == null || csvBytes.length == 0) {
                showError("No valuations to export.");
                return;
            }
            String filename = System.getProperty("user.home") + "/Downloads/valuations_export.csv";
            Files.write(Paths.get(filename), csvBytes);
            showInfo("CSV saved to:\n" + filename);
        } catch (Exception e) {
            showError("Export error: " + e.getMessage());
        }
    }

    private void showInfo(String msg) {
        JOptionPane.showMessageDialog(null, msg, "Success",
            JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(null, msg, "Error",
            JOptionPane.ERROR_MESSAGE);
    }
}
