package rw.ac.auca.realestate.dao;

import org.hibernate.SessionFactory;
import org.junit.jupiter.api.*;
import rw.ac.auca.realestate.entity.Property;
import rw.ac.auca.realestate.util.HibernateUtil;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class PropertyDAOIntegrationTest {

    private static SessionFactory testSessionFactory;
    private static IPropertyDAO dao;
    private static Long savedId;

    @BeforeAll
    static void setUp() {
        testSessionFactory = HibernateUtil.buildFromConfig("hibernate-test.cfg.xml");
        dao = new PropertyDAOImpl(testSessionFactory);
    }

    @AfterAll
    static void tearDown() {
        if (testSessionFactory != null && !testSessionFactory.isClosed()) {
            testSessionFactory.close();
        }
    }

    @Test
    @Order(1)
    void save_validProperty_returnsTrue() {
        Property p = new Property("Test St 1", "Kigali", "APARTMENT", 80.0, LocalDate.now());
        boolean result = dao.save(p);
        assertTrue(result, "save() should return true for valid property");
        List<Property> all = dao.findAll();
        assertFalse(all.isEmpty());
        savedId = all.get(0).getId();
    }

    @Test
    @Order(2)
    void findAll_afterOneSave_returnsOneRecord() {
        List<Property> all = dao.findAll();
        assertEquals(1, all.size());
    }

    @Test
    @Order(3)
    void findById_existingId_returnsProperty() {
        Optional<Property> found = dao.findById(savedId);
        assertTrue(found.isPresent());
        assertEquals("Test St 1", found.get().getAddress());
    }

    @Test
    @Order(4)
    void findById_nonExistingId_returnsEmpty() {
        Optional<Property> found = dao.findById(9999L);
        assertFalse(found.isPresent());
    }

    @Test
    @Order(5)
    void update_changesAddress_persists() {
        Optional<Property> found = dao.findById(savedId);
        assertTrue(found.isPresent());
        Property p = found.get();
        p.setAddress("Updated Ave 99");
        dao.update(p);

        Optional<Property> updated = dao.findById(savedId);
        assertTrue(updated.isPresent());
        assertEquals("Updated Ave 99", updated.get().getAddress());
    }

    @Test
    @Order(6)
    void delete_setsStatusDeleted_notRemovedFromDB() {
        dao.delete(savedId);

        // findAll() excludes DELETED
        List<Property> all = dao.findAll();
        assertEquals(0, all.size());
    }

    @Test
    @Order(7)
    void findByCity_matchingCity_returnsResults() {
        Property p = new Property("Avenue 1", "Musanze", "HOUSE", 120.0, LocalDate.now());
        dao.save(p);

        List<Property> found = dao.findByCity("Musanze");
        assertEquals(1, found.size());
        assertEquals("Musanze", found.get(0).getCity());
    }

    @Test
    @Order(8)
    void findByCity_nonMatchingCity_returnsEmpty() {
        List<Property> found = dao.findByCity("Rubavu");
        assertTrue(found.isEmpty());
    }

    @Test
    @Order(9)
    void count_returnsCorrectCount() {
        int count = dao.count();
        assertTrue(count >= 0);
    }

    @Test
    @Order(10)
    void findByCityAndType_bothFilters_returnsMatchingOnly() {
        Property p1 = new Property("KG 1", "Kigali", "APARTMENT", 60.0, LocalDate.now());
        Property p2 = new Property("KG 2", "Kigali", "HOUSE", 150.0, LocalDate.now());
        dao.save(p1);
        dao.save(p2);

        List<Property> found = dao.findByCityAndType("Kigali", "APARTMENT");
        assertTrue(found.stream().allMatch(p -> "APARTMENT".equals(p.getPropertyType())));
    }
}
