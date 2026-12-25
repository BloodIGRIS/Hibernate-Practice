package com.smarthospital.daoimpl;

import com.smarthospital.dao.DepartmentDAO;
import com.smarthospital.entity.Department;
import com.smarthospital.utility.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class DepartmentDAOImpl implements DepartmentDAO {

    @Override
    public Department save(Department department) {
        Transaction tx = null;
        Session session = HibernateUtil.openSession();
        try {
            tx = session.beginTransaction();
            session.persist(department);
            tx.commit();
            return department;
        } catch (RuntimeException ex) {
            rollback(tx);
            throw ex;
        } finally {
            session.close();
        }
    }

    @Override
    public Department update(Department department) {
        Transaction tx = null;
        Session session = HibernateUtil.openSession();
        try {
            tx = session.beginTransaction();
            Department managed = session.get(Department.class, department.getId());
            if (managed == null) {
                throw new IllegalArgumentException("Department not found");
            }
            managed.setCode(department.getCode());
            managed.setName(department.getName());
            managed.setDescription(department.getDescription());
            managed.setLocation(department.getLocation());
            managed.setPhone(department.getPhone());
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
    public Department findById(Long id) {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery(
                            "select distinct d from Department d left join fetch d.doctors where d.id = :id",
                            Department.class)
                    .setParameter("id", id)
                    .uniqueResult();
        }
    }

    @Override
    public void delete(Long id) {
        Transaction tx = null;
        Session session = HibernateUtil.openSession();
        try {
            tx = session.beginTransaction();
            Department department = session.get(Department.class, id);
            if (department != null) {
                session.remove(department);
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
    public List<Department> findAll() {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery(
                            "select distinct d from Department d left join fetch d.doctors order by d.name",
                            Department.class)
                    .list();
        }
    }

    @Override
    public long count() {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery("select count(d) from Department d", Long.class).uniqueResult();
        }
    }

    @Override
    public boolean hasDoctors(Long departmentId) {
        try (Session session = HibernateUtil.openSession()) {
            long count = session.createQuery(
                            "select count(doc) from Doctor doc where doc.department.id = :id", Long.class)
                    .setParameter("id", departmentId)
                    .uniqueResult();
            return count > 0;
        }
    }

    private void rollback(Transaction tx) {
        if (tx != null && tx.isActive()) {
            tx.rollback();
        }
    }
}
