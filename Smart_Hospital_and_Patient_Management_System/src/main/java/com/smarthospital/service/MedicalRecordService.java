package com.smarthospital.service;

import com.smarthospital.dao.MedicalRecordDAO;
import com.smarthospital.daoimpl.MedicalRecordDAOImpl;
import com.smarthospital.entity.PatientMedicalRecord;

import java.util.List;

/**
 * Business logic for the patient medical record (one-to-one with Patient).
 */
public class MedicalRecordService {

    private final MedicalRecordDAO medicalRecordDAO = new MedicalRecordDAOImpl();

    public List<PatientMedicalRecord> getAllRecords() {
        return medicalRecordDAO.findAll();
    }

    public PatientMedicalRecord getRecordByPatient(Long patientId) {
        if (patientId == null) {
            throw new IllegalArgumentException("Patient id is missing.");
        }
        PatientMedicalRecord record = medicalRecordDAO.findByPatientId(patientId);
        if (record == null) {
            throw new IllegalArgumentException("Medical record not found for this patient.");
        }
        return record;
    }

    public PatientMedicalRecord updateRecord(Long patientId, String allergies, String chronicConditions,
                                             String medicalHistory, String familyHistory, String notes,
                                             String updatedBy) {
        PatientMedicalRecord record = getRecordByPatient(patientId);
        record.setAllergies(clean(allergies));
        record.setChronicConditions(clean(chronicConditions));
        record.setMedicalHistory(clean(medicalHistory));
        record.setFamilyHistory(clean(familyHistory));
        record.setNotes(clean(notes));
        record.setUpdatedBy(clean(updatedBy));
        medicalRecordDAO.update(record);
        return getRecordByPatient(patientId);
    }

    private String clean(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
