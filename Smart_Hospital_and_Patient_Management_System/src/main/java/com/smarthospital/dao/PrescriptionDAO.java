package com.smarthospital.dao;

import com.smarthospital.entity.Prescription;

import java.util.List;

public interface PrescriptionDAO {

    Prescription save(Prescription prescription);

    Prescription update(Prescription prescription);

    Prescription findById(Long id);

    void delete(Long id);

    List<Prescription> findAll();

    List<Prescription> search(String keyword);

    List<Prescription> findByPatient(Long patientId);

    long count();
}
