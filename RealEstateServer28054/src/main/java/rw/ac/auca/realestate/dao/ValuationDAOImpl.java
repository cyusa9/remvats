package rw.ac.auca.realestate.dao;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import rw.ac.auca.realestate.entity.Valuation;
import rw.ac.auca.realestate.util.HibernateUtil;

import java.util.List;
import java.util.Optional;

public class ValuationDAOImpl implements IValuationDAO {

    private final SessionFactory sf;

    public ValuationDAOImpl() { this.sf = HibernateUtil.getSessionFactory(); }
    public ValuationDAOImpl(SessionFactory sf) { this.sf = sf; }

    @Override
    public boolean save(Valuation valuation) {
        Transaction tx = null;
        try (Session session = sf.openSession()) {
            tx = session.beginTransaction();
            session.persist(valuation);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.err.println("[ValuationDAO] save error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean update(Valuation valuation) {
        Transaction tx = null;
        try (Session session = sf.openSession()) {
            tx = session.beginTransaction();
            session.merge(valuation);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            return false;
        }
    }

    @Override
    public boolean delete(long id) {
        Transaction tx = null;
        try (Session session = sf.openSession()) {
            tx = session.beginTransaction();
            Valuation v = session.get(Valuation.class, id);
            if (v == null) return false;
            session.remove(v);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            return false;
        }
    }

    @Override
    public Optional<Valuation> findById(long id) {
        try (Session session = sf.openSession()) {
            return Optional.ofNullable(session.get(Valuation.class, id));
        }
    }

    @Override
    public List<Valuation> findAll() {
        try (Session session = sf.openSession()) {
            return session.createQuery(
                "FROM Valuation v ORDER BY v.valuationDate DESC", Valuation.class
            ).list();
        }
    }

    @Override
    public List<Valuation> findByPropertyId(long propertyId) {
        try (Session session = sf.openSession()) {
            return session.createQuery(
                "FROM Valuation v WHERE v.property.id = :pid ORDER BY v.valuationDate DESC",
                Valuation.class
            ).setParameter("pid", propertyId).list();
        }
    }

    @Override
    public List<Valuation> findByAgentId(long agentId) {
        try (Session session = sf.openSession()) {
            return session.createQuery(
                "FROM Valuation v WHERE v.agent.id = :aid ORDER BY v.valuationDate DESC",
                Valuation.class
            ).setParameter("aid", agentId).list();
        }
    }

    @Override
    public Optional<Valuation> findLatestByPropertyId(long propertyId) {
        try (Session session = sf.openSession()) {
            return session.createQuery(
                "FROM Valuation v WHERE v.property.id = :pid ORDER BY v.valuationDate DESC",
                Valuation.class
            ).setParameter("pid", propertyId).setMaxResults(1).uniqueResultOptional();
        }
    }

    @Override
    public double getAveragePriceByCity(String city) {
        try (Session session = sf.openSession()) {
            Double avg = session.createQuery(
                "SELECT AVG(v.estimatedPrice) FROM Valuation v WHERE v.property.city = :city",
                Double.class
            ).setParameter("city", city).uniqueResult();
            return avg != null ? avg : 0.0;
        }
    }
}
