package com.smarthospital.dao;

import com.smarthospital.entity.Patient;

import java.util.List;

public interface PatientDAO {

    Patient save(Patient patient);

    Patient update(Patient patient);

    Patient findById(Long id);

    void delete(Long id);

    List<Patient> findAll();

    List<Patient> search(String keyword);

    List<Patient> findRecent(int limit);

    long count();

    String nextPatientCode();

    /** True if the patient has appointments, prescriptions or invoices. */
    boolean hasDependentRecords(Long patientId);
}
