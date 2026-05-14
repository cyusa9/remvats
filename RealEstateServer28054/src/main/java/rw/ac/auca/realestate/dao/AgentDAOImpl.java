package rw.ac.auca.realestate.dao;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import rw.ac.auca.realestate.entity.Agent;
import rw.ac.auca.realestate.entity.Property;
import rw.ac.auca.realestate.util.HibernateUtil;

import java.util.List;
import java.util.Optional;

public class AgentDAOImpl implements IAgentDAO {

    private final SessionFactory sf;

    public AgentDAOImpl() { this.sf = HibernateUtil.getSessionFactory(); }
    public AgentDAOImpl(SessionFactory sf) { this.sf = sf; }

    @Override
    public boolean save(Agent agent) {
        Transaction tx = null;
        try (Session session = sf.openSession()) {
            tx = session.beginTransaction();
            session.persist(agent);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.err.println("[AgentDAO] save error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean update(Agent agent) {
        Transaction tx = null;
        try (Session session = sf.openSession()) {
            tx = session.beginTransaction();
            session.merge(agent);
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
            Agent a = session.get(Agent.class, id);
            if (a == null) return false;
            if (a.getUser() != null) {
                a.getUser().setActive(false);
                session.merge(a.getUser());
            } else {
                session.remove(a);
            }
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            return false;
        }
    }

    @Override
    public Optional<Agent> findById(long id) {
        try (Session session = sf.openSession()) {
            return Optional.ofNullable(session.get(Agent.class, id));
        }
    }

    @Override
    public List<Agent> findAll() {
        try (Session session = sf.openSession()) {
            return session.createQuery("FROM Agent ORDER BY fullName", Agent.class).list();
        }
    }

    @Override
    public List<Agent> findBySpecialisation(String specialisation) {
        try (Session session = sf.openSession()) {
            return session.createQuery(
                "FROM Agent WHERE specialisation = :spec ORDER BY fullName", Agent.class
            ).setParameter("spec", specialisation).list();
        }
    }

    @Override
    public boolean assignToProperty(long agentId, long propertyId) {
        Transaction tx = null;
        try (Session session = sf.openSession()) {
            tx = session.beginTransaction();
            Agent agent = session.get(Agent.class, agentId);
            Property property = session.get(Property.class, propertyId);
            if (agent == null || property == null) return false;
            agent.getProperties().add(property);
            session.merge(agent);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            return false;
        }
    }

    @Override
    public List<Agent> findTopByValuationCount(int limit) {
        try (Session session = sf.openSession()) {
            return session.createQuery(
                "SELECT a FROM Agent a LEFT JOIN a.valuations v GROUP BY a ORDER BY COUNT(v) DESC",
                Agent.class
            ).setMaxResults(limit).list();
        }
    }

    @Override
    public Optional<Agent> findByEmail(String email) {
        try (Session session = sf.openSession()) {
            return session.createQuery("FROM Agent WHERE email = :email", Agent.class)
                          .setParameter("email", email).uniqueResultOptional();
        }
    }

    @Override
    public Optional<Agent> findByLicense(String license) {
        try (Session session = sf.openSession()) {
            return session.createQuery("FROM Agent WHERE licenseNumber = :lic", Agent.class)
                          .setParameter("lic", license).uniqueResultOptional();
        }
    }
}
