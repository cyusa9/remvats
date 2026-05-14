package rw.ac.auca.realestate.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import rw.ac.auca.realestate.dao.IAgentDAO;
import rw.ac.auca.realestate.dao.IPropertyDAO;
import rw.ac.auca.realestate.dao.IValuationDAO;
import rw.ac.auca.realestate.entity.Agent;
import rw.ac.auca.realestate.entity.Property;
import rw.ac.auca.realestate.entity.Valuation;
import rw.ac.auca.realestate.remote.INotificationService;

import java.rmi.RemoteException;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ValuationServiceTest {

    @Mock private IValuationDAO valuationDAO;
    @Mock private IPropertyDAO propertyDAO;
    @Mock private IAgentDAO agentDAO;
    @Mock private INotificationService notifService;

    private ValuationServiceImpl service;

    @BeforeEach
    void setUp() throws RemoteException {
        service = new ValuationServiceImpl(valuationDAO, propertyDAO, agentDAO, notifService);
    }

    // ── BV1: Price must be positive ──────────────────────────────────────────

    @Test
    void addValuation_zeroPrize_returnsFalse() throws RemoteException {
        Valuation v = validValuation();
        v.setEstimatedPrice(0.0);

        assertFalse(service.addValuation(v));
        verify(valuationDAO, never()).save(any());
    }

    @Test
    void addValuation_negativePrize_returnsFalse() throws RemoteException {
        Valuation v = validValuation();
        v.setEstimatedPrice(-5000.0);

        assertFalse(service.addValuation(v));
        verify(valuationDAO, never()).save(any());
    }

    // ── BV3: No future dates ─────────────────────────────────────────────────

    @Test
    void addValuation_futureDateRejected() throws RemoteException {
        Valuation v = validValuation();
        v.setValuationDate(LocalDate.now().plusDays(1));

        assertFalse(service.addValuation(v));
        verify(valuationDAO, never()).save(any());
    }

    // ── BV4: Cannot valuate SOLD property ────────────────────────────────────

    @Test
    void addValuation_soldProperty_returnsFalse() throws RemoteException {
        Property soldProp = validProperty();
        soldProp.setStatus("SOLD");
        when(propertyDAO.findById(1L)).thenReturn(Optional.of(soldProp));

        Valuation v = validValuation();

        assertFalse(service.addValuation(v));
        verify(valuationDAO, never()).save(any());
    }

    // ── BV5: Agent required ──────────────────────────────────────────────────

    @Test
    void addValuation_noAgent_returnsFalse() throws RemoteException {
        Valuation v = validValuation();
        v.setAgent(null);

        assertFalse(service.addValuation(v));
        verify(valuationDAO, never()).save(any());
    }

    // ── Happy path ───────────────────────────────────────────────────────────

    @Test
    void addValuation_valid_savesAndSendsNotification() throws RemoteException {
        Property prop = validProperty();
        when(propertyDAO.findById(1L)).thenReturn(Optional.of(prop));
        when(valuationDAO.save(any())).thenReturn(true);

        Valuation v = validValuation();
        boolean result = service.addValuation(v);

        assertTrue(result);
        verify(valuationDAO, times(1)).save(v);
        verify(notifService, times(1)).sendPriceAlert(1L, 45_000_000.0);
    }

    // ── TV5: Required fields ─────────────────────────────────────────────────

    @Test
    void addValuation_noProperty_returnsFalse() throws RemoteException {
        Valuation v = validValuation();
        v.setProperty(null);

        assertFalse(service.addValuation(v));
    }

    @Test
    void addValuation_noDate_returnsFalse() throws RemoteException {
        Valuation v = validValuation();
        v.setValuationDate(null);

        assertFalse(service.addValuation(v));
    }

    // Helpers
    private Property validProperty() {
        Property p = new Property("KG 12 Ave", "Kigali", "APARTMENT", 85.0, LocalDate.now());
        p.setId(1L);
        p.setStatus("AVAILABLE");
        return p;
    }

    private Agent validAgent() {
        Agent a = new Agent("Grace", "grace@rrh.rw", "RW-2023-00001", LocalDate.now());
        a.setId(1L);
        return a;
    }

    private Valuation validValuation() {
        return new Valuation(validProperty(), validAgent(), 45_000_000.0,
            "COMPARATIVE", LocalDate.now());
    }
}
