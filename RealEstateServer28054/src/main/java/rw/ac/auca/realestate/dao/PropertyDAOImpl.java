package rw.ac.auca.realestate.dao;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import rw.ac.auca.realestate.entity.Property;
import rw.ac.auca.realestate.util.HibernateUtil;

import java.util.List;
import java.util.Optional;

public class PropertyDAOImpl implements IPropertyDAO {

    private final SessionFactory sf;

    public PropertyDAOImpl() { this.sf = HibernateUtil.getSessionFactory(); }
    public PropertyDAOImpl(SessionFactory sf) { this.sf = sf; }

    @Override
    public boolean save(Property property) {
        Transaction tx = null;
        try (Session session = sf.openSession()) {
            tx = session.beginTransaction();
            session.persist(property);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.err.println("[PropertyDAO] save error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean update(Property property) {
        Transaction tx = null;
        try (Session session = sf.openSession()) {
            tx = session.beginTransaction();
            session.merge(property);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.err.println("[PropertyDAO] update error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean delete(long id) {
        // Soft delete — never remove from DB
        Transaction tx = null;
        try (Session session = sf.openSession()) {
            tx = session.beginTransaction();
            Property p = session.get(Property.class, id);
            if (p == null) return false;
            p.setStatus("DELETED");
            session.merge(p);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            return false;
        }
    }

    @Override
    public Optional<Property> findById(long id) {
        try (Session session = sf.openSession()) {
            return Optional.ofNullable(session.get(Property.class, id));
        }
    }

    @Override
    public List<Property> findAll() {
        try (Session session = sf.openSession()) {
            return session.createQuery(
                "FROM Property WHERE status != 'DELETED' ORDER BY listedDate DESC",
                Property.class
            ).list();
        }
    }

    @Override
    public List<Property> findByCity(String city) {
        try (Session session = sf.openSession()) {
            return session.createQuery(
                "FROM Property WHERE city = :city AND status != 'DELETED'",
                Property.class
            ).setParameter("city", city).list();
        }
    }

    @Override
    public List<Property> findByType(String propertyType) {
        try (Session session = sf.openSession()) {
            return session.createQuery(
                "FROM Property WHERE propertyType = :type AND status != 'DELETED'",
                Property.class
            ).setParameter("type", propertyType).list();
        }
    }

    @Override
    public List<Property> findByCityAndType(String city, String propertyType) {
        try (Session session = sf.openSession()) {
            String hql = "FROM Property WHERE status != 'DELETED'";
            if (city != null && !city.isBlank()) hql += " AND city = :city";
            if (propertyType != null && !propertyType.isBlank()) hql += " AND propertyType = :type";
            var query = session.createQuery(hql, Property.class);
            if (city != null && !city.isBlank()) query.setParameter("city", city);
            if (propertyType != null && !propertyType.isBlank()) query.setParameter("type", propertyType);
            return query.list();
        }
    }

    @Override
    public List<Property> findByStatus(String status) {
        try (Session session = sf.openSession()) {
            return session.createQuery(
                "FROM Property WHERE status = :status", Property.class
            ).setParameter("status", status).list();
        }
    }

    @Override
    public int count() {
        try (Session session = sf.openSession()) {
            Long count = session.createQuery(
                "SELECT COUNT(p) FROM Property p WHERE p.status != 'DELETED'", Long.class
            ).uniqueResult();
            return count != null ? count.intValue() : 0;
        }
    }
}
