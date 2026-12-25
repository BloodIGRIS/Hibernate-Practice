package com.smarthospital.dao;

import com.smarthospital.entity.PatientMedicalRecord;

import java.util.List;

public interface MedicalRecordDAO {

    PatientMedicalRecord findById(Long id);

    PatientMedicalRecord findByPatientId(Long patientId);

    /** All records with their patient initialised. */
    List<PatientMedicalRecord> findAll();

    void save(PatientMedicalRecord record);

    void update(PatientMedicalRecord record);
}
