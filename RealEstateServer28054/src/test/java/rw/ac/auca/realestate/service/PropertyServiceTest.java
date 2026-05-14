package rw.ac.auca.realestate.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import rw.ac.auca.realestate.dao.IPropertyDAO;
import rw.ac.auca.realestate.entity.Property;

import java.rmi.RemoteException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PropertyServiceTest {

    @Mock
    private IPropertyDAO propertyDAO;

    private PropertyServiceImpl service;

    @BeforeEach
    void setUp() throws RemoteException {
        service = new PropertyServiceImpl(propertyDAO);
    }

    // ── BV2: Minimum area ────────────────────────────────────────────────────

    @Test
    void addProperty_areaBelowMinimum_returnsFalseAndNoDAOCall() throws RemoteException {
        Property p = validProperty();
        p.setAreaM2(5.0);

        boolean result = service.addProperty(p);

        assertFalse(result, "Should reject area < 10 m²");
        verify(propertyDAO, never()).save(any());
    }

    @Test
    void addProperty_areaExactlyMinimum_callsDAO() throws RemoteException {
        Property p = validProperty();
        p.setAreaM2(10.0);
        when(propertyDAO.save(any())).thenReturn(true);

        boolean result = service.addProperty(p);

        assertTrue(result);
        verify(propertyDAO, times(1)).save(p);
    }

    // ── TV5: Required fields ─────────────────────────────────────────────────

    @Test
    void addProperty_missingAddress_returnsFalse() throws RemoteException {
        Property p = validProperty();
        p.setAddress("");

        assertFalse(service.addProperty(p));
        verify(propertyDAO, never()).save(any());
    }

    @Test
    void addProperty_missingCity_returnsFalse() throws RemoteException {
        Property p = validProperty();
        p.setCity(null);

        assertFalse(service.addProperty(p));
        verify(propertyDAO, never()).save(any());
    }

    @Test
    void addProperty_missingPropertyType_returnsFalse() throws RemoteException {
        Property p = validProperty();
        p.setPropertyType(null);

        assertFalse(service.addProperty(p));
        verify(propertyDAO, never()).save(any());
    }

    // ── Happy path ───────────────────────────────────────────────────────────

    @Test
    void addProperty_validProperty_returnsTrue() throws RemoteException {
        Property p = validProperty();
        when(propertyDAO.save(p)).thenReturn(true);

        assertTrue(service.addProperty(p));
        verify(propertyDAO, times(1)).save(p);
    }

    @Test
    void getAllProperties_delegatesToDAO() throws RemoteException {
        Property p = validProperty();
        when(propertyDAO.findAll()).thenReturn(List.of(p));

        List<Property> result = service.getAllProperties();

        assertEquals(1, result.size());
        verify(propertyDAO).findAll();
    }

    @Test
    void deleteProperty_callsDAODelete() throws RemoteException {
        when(propertyDAO.delete(1L)).thenReturn(true);

        assertTrue(service.deleteProperty(1L));
        verify(propertyDAO).delete(1L);
    }

    @Test
    void getPropertyById_returnsNullWhenNotFound() throws RemoteException {
        when(propertyDAO.findById(999L)).thenReturn(Optional.empty());

        assertNull(service.getPropertyById(999L));
    }

    // Helper
    private Property validProperty() {
        return new Property("KG 12 Ave", "Kigali", "APARTMENT", 85.0, LocalDate.now());
    }
}
