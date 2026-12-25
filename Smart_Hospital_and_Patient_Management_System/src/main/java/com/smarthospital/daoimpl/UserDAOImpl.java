package com.smarthospital.daoimpl;

import com.smarthospital.dao.UserDAO;
import com.smarthospital.entity.User;
import com.smarthospital.utility.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class UserDAOImpl implements UserDAO {

    @Override
    public User save(User user) {
        Transaction tx = null;
        Session session = HibernateUtil.openSession();
        try {
            tx = session.beginTransaction();
            session.persist(user);
            tx.commit();
            return user;
        } catch (RuntimeException ex) {
            rollback(tx);
            throw ex;
        } finally {
            session.close();
        }
    }

    @Override
    public User update(User user) {
        Transaction tx = null;
        Session session = HibernateUtil.openSession();
        try {
            tx = session.beginTransaction();
            User managed = session.get(User.class, user.getId());
            if (managed == null) {
                throw new IllegalArgumentException("User not found");
            }
            managed.setUsername(user.getUsername());
            managed.setFullName(user.getFullName());
            managed.setEmail(user.getEmail());
            managed.setRole(user.getRole());
            managed.setActive(user.isActive());
            if (user.getPassword() != null && !user.getPassword().isBlank()) {
                managed.setPassword(user.getPassword());
            }
            tx.commit();
            return managed;
        } catch (RuntimeException ex) {
            rollback(tx);
            throw ex;
        } finally {
            session.close();
        }
    }

    @Override
    public User findById(Long id) {
        try (Session session = HibernateUtil.openSession()) {
            return session.get(User.class, id);
        }
    }

    @Override
    public User findByUsername(String username) {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery(
                            "from User u where lower(u.username) = lower(:username)", User.class)
                    .setParameter("username", username)
                    .uniqueResult();
        }
    }

    @Override
    public List<User> findAll() {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery("from User u order by u.fullName", User.class).list();
        }
    }

    @Override
    public void delete(Long id) {
        Transaction tx = null;
        Session session = HibernateUtil.openSession();
        try {
            tx = session.beginTransaction();
            User user = session.get(User.class, id);
            if (user != null) {
                session.remove(user);
            }
            tx.commit();
        } catch (RuntimeException ex) {
            rollback(tx);
            throw ex;
        } finally {
            session.close();
        }
    }

    @Override
    public long count() {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery("select count(u) from User u", Long.class).uniqueResult();
        }
    }

    @Override
    public long countByRole(String role) {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery("select count(u) from User u where u.role = :role", Long.class)
                    .setParameter("role", role)
                    .uniqueResult();
        }
    }

    private void rollback(Transaction tx) {
        if (tx != null && tx.isActive()) {
            tx.rollback();
        }
    }
}
