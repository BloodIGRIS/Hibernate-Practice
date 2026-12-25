package com.smarthospital.daoimpl;

import com.smarthospital.dao.PrescriptionDAO;
import com.smarthospital.entity.Doctor;
import com.smarthospital.entity.Patient;
import com.smarthospital.entity.Prescription;
import com.smarthospital.entity.PrescriptionItem;
import com.smarthospital.utility.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.ArrayList;
import java.util.List;

public class PrescriptionDAOImpl implements PrescriptionDAO {

    private static final String BASE_QUERY =
            "select distinct p from Prescription p join fetch p.patient join fetch p.doctor d"
                    + " left join fetch d.department left join fetch p.items";

    @Override
    public Prescription save(Prescription prescription) {
        Transaction tx = null;
        Session session = HibernateUtil.openSession();
        try {
            tx = session.beginTransaction();
            attachPatientAndDoctor(session, prescription);
            for (PrescriptionItem item : prescription.getItems()) {
                item.setPrescription(prescription);
            }
            session.persist(prescription);
            tx.commit();
            return prescription;
        } catch (RuntimeException ex) {
            rollback(tx);
            throw ex;
        } finally {
            session.close();
        }
    }

    @Override
    public Prescription update(Prescription prescription) {
        Transaction tx = null;
        Session session = HibernateUtil.openSession();
        try {
            tx = session.beginTransaction();
            Prescription managed = session.createQuery(
                            "select distinct p from Prescription p left join fetch p.items where p.id = :id",
                            Prescription.class)
                    .setParameter("id", prescription.getId())
                    .uniqueResult();
            if (managed == null) {
                throw new IllegalArgumentException("Prescription not found");
            }
            attachPatientAndDoctor(session, prescription);
            managed.setPatient(prescription.getPatient());
            managed.setDoctor(prescription.getDoctor());
            managed.setDiagnosis(prescription.getDiagnosis());
            managed.setAdvice(prescription.getAdvice());
            managed.setFollowUpDate(prescription.getFollowUpDate());

            // orphanRemoval deletes the old medicine rows; the new ones are inserted.
            managed.clearItems();
            session.flush();
            List<PrescriptionItem> newItems = new ArrayList<>(prescription.getItems());
            for (PrescriptionItem item : newItems) {
                if (item.getMedicineName() != null && !item.getMedicineName().isBlank()) {
                    item.setId(null);
                    managed.addItem(item);
                }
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

    private void attachPatientAndDoctor(Session session, Prescription prescription) {
        if (prescription.getPatient() != null && prescription.getPatient().getId() != null) {
            Patient patient = session.get(Patient.class, prescription.getPatient().getId());
            if (patient == null) {
                throw new IllegalArgumentException("Selected patient does not exist");
            }
            prescription.setPatient(patient);
        }
        if (prescription.getDoctor() != null && prescription.getDoctor().getId() != null) {
            Doctor doctor = session.get(Doctor.class, prescription.getDoctor().getId());
            if (doctor == null) {
                throw new IllegalArgumentException("Selected doctor does not exist");
            }
            prescription.setDoctor(doctor);
        }
    }

    @Override
    public Prescription findById(Long id) {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery(BASE_QUERY + " where p.id = :id", Prescription.class)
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
            Prescription prescription = session.get(Prescription.class, id);
            if (prescription != null) {
                prescription.clearItems();
                session.remove(prescription);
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
    public List<Prescription> findAll() {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery(
                            BASE_QUERY + " order by p.createdAt desc, p.id desc", Prescription.class)
                    .list();
        }
    }

    @Override
    public List<Prescription> search(String keyword) {
        try (Session session = HibernateUtil.openSession()) {
            String hql = BASE_QUERY
                    + " where lower(concat(p.patient.firstName, ' ', p.patient.lastName)) like :kw"
                    + " or lower(concat(p.doctor.firstName, ' ', p.doctor.lastName)) like :kw"
                    + " or lower(p.diagnosis) like :kw"
                    + " or lower(p.patient.patientCode) like :kw"
                    + " order by p.createdAt desc, p.id desc";
            return session.createQuery(hql, Prescription.class)
                    .setParameter("kw", "%" + keyword.toLowerCase() + "%")
                    .list();
        }
    }

    @Override
    public List<Prescription> findByPatient(Long patientId) {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery(
                            BASE_QUERY + " where p.patient.id = :id order by p.createdAt desc, p.id desc",
                            Prescription.class)
                    .setParameter("id", patientId)
                    .list();
        }
    }

    @Override
    public long count() {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery("select count(p) from Prescription p", Long.class).uniqueResult();
        }
    }

    private void rollback(Transaction tx) {
        if (tx != null && tx.isActive()) {
            tx.rollback();
        }
    }
}
