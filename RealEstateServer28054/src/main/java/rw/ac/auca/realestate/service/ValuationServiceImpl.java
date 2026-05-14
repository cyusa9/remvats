package rw.ac.auca.realestate.service;

import rw.ac.auca.realestate.dao.IAgentDAO;
import rw.ac.auca.realestate.dao.IPropertyDAO;
import rw.ac.auca.realestate.dao.IValuationDAO;
import rw.ac.auca.realestate.entity.Property;
import rw.ac.auca.realestate.entity.Valuation;
import rw.ac.auca.realestate.remote.INotificationService;
import rw.ac.auca.realestate.remote.IValuationService;
import rw.ac.auca.realestate.report.ReportGenerator;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ValuationServiceImpl extends UnicastRemoteObject implements IValuationService {

    private final IValuationDAO valuationDAO;
    private final IPropertyDAO propertyDAO;
    private final IAgentDAO agentDAO;
    private final INotificationService notifService;

    public ValuationServiceImpl(IValuationDAO valuationDAO, IPropertyDAO propertyDAO,
                                 IAgentDAO agentDAO, INotificationService notifService)
            throws RemoteException {
        super();
        this.valuationDAO = valuationDAO;
        this.propertyDAO = propertyDAO;
        this.agentDAO = agentDAO;
        this.notifService = notifService;
    }

    @Override
    public boolean addValuation(Valuation v) throws RemoteException {
        // TV5 — Required objects
        if (v.getProperty() == null || v.getProperty().getId() == null) {
            log("addValuation: property required"); return false;
        }
        if (v.getAgent() == null || v.getAgent().getId() == null) {
            log("addValuation: agent required"); return false;  // BV5
        }
        if (v.getEstimatedPrice() == null) {
            log("addValuation: price required"); return false;
        }
        if (v.getValuationDate() == null) {
            log("addValuation: date required"); return false;
        }

        // BV1 — Price must be positive
        if (v.getEstimatedPrice() <= 0) {
            log("addValuation: price <= 0"); return false;
        }

        // BV3 — Valuation date cannot be future
        if (v.getValuationDate().isAfter(LocalDate.now())) {
            log("addValuation: future date"); return false;
        }

        // BV4 — Cannot valuate a sold property
        Property prop = propertyDAO.findById(v.getProperty().getId()).orElse(null);
        if (prop == null) return false;
        if ("SOLD".equals(prop.getStatus())) {
            log("addValuation: property is SOLD"); return false;
        }

        boolean saved = valuationDAO.save(v);
        if (saved) {
            // Trigger price alert notification
            try {
                notifService.sendPriceAlert(prop.getId(), v.getEstimatedPrice());
            } catch (Exception e) {
                log("notification failed (non-critical): " + e.getMessage());
            }
        }
        return saved;
    }

    @Override
    public boolean updateValuation(Valuation v) throws RemoteException {
        if (v.getId() == null) return false;
        if (v.getEstimatedPrice() != null && v.getEstimatedPrice() <= 0) return false;
        if (v.getValuationDate() != null && v.getValuationDate().isAfter(LocalDate.now())) return false;
        return valuationDAO.update(v);
    }

    @Override
    public boolean deleteValuation(long id) throws RemoteException {
        return valuationDAO.delete(id);
    }

    @Override
    public List<Valuation> getAllValuations() throws RemoteException {
        try { return valuationDAO.findAll(); }
        catch (Exception e) { return new ArrayList<>(); }
    }

    @Override
    public List<Valuation> getValuationsByProperty(long propertyId) throws RemoteException {
        return valuationDAO.findByPropertyId(propertyId);
    }

    @Override
    public List<Valuation> getValuationsByAgent(long agentId) throws RemoteException {
        return valuationDAO.findByAgentId(agentId);
    }

    @Override
    public Valuation getLatestValuation(long propertyId) throws RemoteException {
        return valuationDAO.findLatestByPropertyId(propertyId).orElse(null);
    }

    @Override
    public double getAveragePriceByCity(String city) throws RemoteException {
        return valuationDAO.getAveragePriceByCity(city);
    }

    @Override
    public byte[] exportValuationReportPDF(long propertyId) throws RemoteException {
        try {
            Property prop = propertyDAO.findById(propertyId).orElse(null);
            if (prop == null) return new byte[0];
            List<Valuation> valuations = valuationDAO.findByPropertyId(propertyId);
            return ReportGenerator.generateValuationPDF(prop, valuations);
        } catch (Exception e) {
            log("PDF export error: " + e.getMessage());
            return new byte[0];
        }
    }

    @Override
    public byte[] exportAllValuationsCSV() throws RemoteException {
        try {
            List<Valuation> all = valuationDAO.findAll();
            return ReportGenerator.generateValuationsCSV(all);
        } catch (Exception e) {
            log("CSV export error: " + e.getMessage());
            return new byte[0];
        }
    }

    private void log(String msg) { System.out.println("[ValuationService] " + msg); }
}
