package com.smarthospital.daoimpl;

import com.smarthospital.dao.PatientDAO;
import com.smarthospital.entity.Patient;
import com.smarthospital.utility.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class PatientDAOImpl implements PatientDAO {

    private static final String BASE_QUERY = "select p from Patient p left join fetch p.medicalRecord";

    @Override
    public Patient save(Patient patient) {
        Transaction tx = null;
        Session session = HibernateUtil.openSession();
        try {
            tx = session.beginTransaction();
            session.persist(patient);
            tx.commit();
            return patient;
        } catch (RuntimeException ex) {
            rollback(tx);
            throw ex;
        } finally {
            session.close();
        }
    }

    @Override
    public Patient update(Patient patient) {
        Transaction tx = null;
        Session session = HibernateUtil.openSession();
        try {
            tx = session.beginTransaction();
            Patient managed = session.get(Patient.class, patient.getId());
            if (managed == null) {
                throw new IllegalArgumentException("Patient not found");
            }
            managed.setFirstName(patient.getFirstName());
            managed.setLastName(patient.getLastName());
            managed.setGender(patient.getGender());
            managed.setDateOfBirth(patient.getDateOfBirth());
            managed.setPhone(patient.getPhone());
            managed.setEmail(patient.getEmail());
            managed.setAddress(patient.getAddress());
            managed.setBloodGroup(patient.getBloodGroup());
            managed.setEmergencyContactName(patient.getEmergencyContactName());
            managed.setEmergencyContactPhone(patient.getEmergencyContactPhone());
            managed.setActive(patient.isActive());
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
    public Patient findById(Long id) {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery(BASE_QUERY + " where p.id = :id", Patient.class)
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
            Patient patient = session.get(Patient.class, id);
            if (patient != null) {
                session.remove(patient);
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
    public List<Patient> findAll() {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery(BASE_QUERY + " order by p.id desc", Patient.class).list();
        }
    }

    @Override
    public List<Patient> search(String keyword) {
        try (Session session = HibernateUtil.openSession()) {
            String hql = BASE_QUERY
                    + " where lower(p.firstName) like :kw"
                    + " or lower(p.lastName) like :kw"
                    + " or lower(concat(p.firstName, ' ', p.lastName)) like :kw"
                    + " or lower(p.patientCode) like :kw"
                    + " or p.phone like :kw"
                    + " or lower(coalesce(p.email, '')) like :kw"
                    + " order by p.firstName, p.lastName";
            return session.createQuery(hql, Patient.class)
                    .setParameter("kw", "%" + keyword.toLowerCase() + "%")
                    .list();
        }
    }

    @Override
    public List<Patient> findRecent(int limit) {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery(BASE_QUERY + " order by p.registeredAt desc, p.id desc", Patient.class)
                    .setMaxResults(limit)
                    .list();
        }
    }

    @Override
    public long count() {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery("select count(p) from Patient p", Long.class).uniqueResult();
        }
    }

    @Override
    public String nextPatientCode() {
        try (Session session = HibernateUtil.openSession()) {
            Long maxId = session.createQuery("select coalesce(max(p.id), 0) from Patient p", Long.class).uniqueResult();
            return String.format("PAT-%04d", (maxId == null ? 0 : maxId) + 1);
        }
    }

    @Override
    public boolean hasDependentRecords(Long patientId) {
        try (Session session = HibernateUtil.openSession()) {
            long appointments = session.createQuery(
                            "select count(a) from Appointment a where a.patient.id = :id", Long.class)
                    .setParameter("id", patientId).uniqueResult();
            long prescriptions = session.createQuery(
                            "select count(p) from Prescription p where p.patient.id = :id", Long.class)
                    .setParameter("id", patientId).uniqueResult();
            long invoices = session.createQuery(
                            "select count(i) from Invoice i where i.patient.id = :id", Long.class)
                    .setParameter("id", patientId).uniqueResult();
            return appointments + prescriptions + invoices > 0;
        }
    }

    private void rollback(Transaction tx) {
        if (tx != null && tx.isActive()) {
            tx.rollback();
        }
    }
}
