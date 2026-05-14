package rw.ac.auca.realestate.dao;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import rw.ac.auca.realestate.entity.User;
import rw.ac.auca.realestate.util.HibernateUtil;

import java.util.List;
import java.util.Optional;

public class UserDAOImpl implements IUserDAO {

    private final SessionFactory sf;

    public UserDAOImpl() { this.sf = HibernateUtil.getSessionFactory(); }
    public UserDAOImpl(SessionFactory sf) { this.sf = sf; }

    @Override
    public boolean save(User user) {
        Transaction tx = null;
        try (Session session = sf.openSession()) {
            tx = session.beginTransaction();
            session.persist(user);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.err.println("[UserDAO] save error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean update(User user) {
        Transaction tx = null;
        try (Session session = sf.openSession()) {
            tx = session.beginTransaction();
            session.merge(user);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            return false;
        }
    }

    @Override
    public boolean deactivate(long id) {
        Transaction tx = null;
        try (Session session = sf.openSession()) {
            tx = session.beginTransaction();
            User u = session.get(User.class, id);
            if (u == null) return false;
            u.setActive(false);
            session.merge(u);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            return false;
        }
    }

    @Override
    public Optional<User> findById(long id) {
        try (Session session = sf.openSession()) {
            return Optional.ofNullable(session.get(User.class, id));
        }
    }

    @Override
    public Optional<User> findByUsername(String username) {
        try (Session session = sf.openSession()) {
            return session.createQuery("FROM User WHERE username = :u", User.class)
                          .setParameter("u", username).uniqueResultOptional();
        }
    }

    @Override
    public List<User> findAll() {
        try (Session session = sf.openSession()) {
            return session.createQuery("FROM User ORDER BY username", User.class).list();
        }
    }
}
