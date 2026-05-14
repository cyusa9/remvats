package rw.ac.auca.realestate.dao;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import rw.ac.auca.realestate.entity.MarketTrend;
import rw.ac.auca.realestate.util.HibernateUtil;

import java.util.List;

public class MarketTrendDAOImpl implements IMarketTrendDAO {

    private final SessionFactory sf;

    public MarketTrendDAOImpl() { this.sf = HibernateUtil.getSessionFactory(); }
    public MarketTrendDAOImpl(SessionFactory sf) { this.sf = sf; }

    @Override
    public boolean save(MarketTrend trend) {
        Transaction tx = null;
        try (Session session = sf.openSession()) {
            tx = session.beginTransaction();
            session.persist(trend);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            return false;
        }
    }

    @Override
    public boolean update(MarketTrend trend) {
        Transaction tx = null;
        try (Session session = sf.openSession()) {
            tx = session.beginTransaction();
            session.merge(trend);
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
            MarketTrend m = session.get(MarketTrend.class, id);
            if (m == null) return false;
            session.remove(m);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            return false;
        }
    }

    @Override
    public List<MarketTrend> findAll() {
        try (Session session = sf.openSession()) {
            return session.createQuery(
                "FROM MarketTrend ORDER BY year DESC, quarter DESC", MarketTrend.class
            ).list();
        }
    }

    @Override
    public List<MarketTrend> findByCityAndYear(String city, int year) {
        try (Session session = sf.openSession()) {
            return session.createQuery(
                "FROM MarketTrend WHERE city = :city AND year = :year ORDER BY quarter",
                MarketTrend.class
            ).setParameter("city", city).setParameter("year", year).list();
        }
    }

    @Override
    public List<MarketTrend> findByPropertyType(String propertyType) {
        try (Session session = sf.openSession()) {
            return session.createQuery(
                "FROM MarketTrend WHERE propertyType = :type ORDER BY year DESC, quarter DESC",
                MarketTrend.class
            ).setParameter("type", propertyType).list();
        }
    }
}
