package com.smarthospital.daoimpl;

import com.smarthospital.dao.MedicalRecordDAO;
import com.smarthospital.entity.Patient;
import com.smarthospital.entity.PatientMedicalRecord;
import com.smarthospital.utility.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class MedicalRecordDAOImpl implements MedicalRecordDAO {

    @Override
    public PatientMedicalRecord findById(Long id) {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery(
                            "select r from PatientMedicalRecord r join fetch r.patient where r.id = :id",
                            PatientMedicalRecord.class)
                    .setParameter("id", id)
                    .uniqueResult();
        }
    }

    @Override
    public PatientMedicalRecord findByPatientId(Long patientId) {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery(
                            "select r from PatientMedicalRecord r join fetch r.patient where r.patient.id = :pid",
                            PatientMedicalRecord.class)
                    .setParameter("pid", patientId)
                    .uniqueResult();
        }
    }

    @Override
    public List<PatientMedicalRecord> findAll() {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery(
                            "select r from PatientMedicalRecord r join fetch r.patient"
                                    + " order by r.lastUpdated desc",
                            PatientMedicalRecord.class)
                    .list();
        }
    }

    @Override
    public void save(PatientMedicalRecord record) {
        Transaction tx = null;
        Session session = HibernateUtil.openSession();
        try {
            tx = session.beginTransaction();
            if (record.getPatient() != null && record.getPatient().getId() != null) {
                Patient managed = session.get(Patient.class, record.getPatient().getId());
                record.setPatient(managed);
            }
            session.persist(record);
            tx.commit();
        } catch (RuntimeException ex) {
            rollback(tx);
            throw ex;
        } finally {
            session.close();
        }
    }

    @Override
    public void update(PatientMedicalRecord record) {
        Transaction tx = null;
        Session session = HibernateUtil.openSession();
        try {
            tx = session.beginTransaction();
            PatientMedicalRecord managed = null;
            if (record.getId() != null) {
                managed = session.get(PatientMedicalRecord.class, record.getId());
            } else if (record.getPatient() != null && record.getPatient().getId() != null) {
                managed = session.createQuery(
                                "from PatientMedicalRecord r where r.patient.id = :pid",
                                PatientMedicalRecord.class)
                        .setParameter("pid", record.getPatient().getId())
                        .uniqueResult();
            }
            if (managed == null) {
                throw new IllegalArgumentException("Medical record not found");
            }
            managed.setAllergies(record.getAllergies());
            managed.setChronicConditions(record.getChronicConditions());
            managed.setMedicalHistory(record.getMedicalHistory());
            managed.setFamilyHistory(record.getFamilyHistory());
            managed.setNotes(record.getNotes());
            managed.setUpdatedBy(record.getUpdatedBy());
            tx.commit();
        } catch (RuntimeException ex) {
            rollback(tx);
            throw ex;
        } finally {
            session.close();
        }
    }

    private void rollback(Transaction tx) {
        if (tx != null && tx.isActive()) {
            tx.rollback();
        }
    }
}
