package com.smarthospital.service;

import com.smarthospital.dao.DoctorDAO;
import com.smarthospital.dao.PatientDAO;
import com.smarthospital.dao.PrescriptionDAO;
import com.smarthospital.daoimpl.DoctorDAOImpl;
import com.smarthospital.daoimpl.PatientDAOImpl;
import com.smarthospital.daoimpl.PrescriptionDAOImpl;
import com.smarthospital.entity.Doctor;
import com.smarthospital.entity.Patient;
import com.smarthospital.entity.Prescription;
import com.smarthospital.entity.PrescriptionItem;

import java.util.ArrayList;
import java.util.List;

/**
 * Business logic for prescriptions and their medicines.
 */
public class PrescriptionService {

    private final PrescriptionDAO prescriptionDAO = new PrescriptionDAOImpl();
    private final PatientDAO patientDAO = new PatientDAOImpl();
    private final DoctorDAO doctorDAO = new DoctorDAOImpl();

    public List<Prescription> getAllPrescriptions() {
        return prescriptionDAO.findAll();
    }

    public List<Prescription> searchPrescriptions(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return prescriptionDAO.findAll();
        }
        return prescriptionDAO.search(keyword.trim());
    }

    public List<Prescription> getPrescriptionsByPatient(Long patientId) {
        return prescriptionDAO.findByPatient(patientId);
    }

    public Prescription getPrescription(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Prescription id is missing.");
        }
        Prescription prescription = prescriptionDAO.findById(id);
        if (prescription == null) {
            throw new IllegalArgumentException("Prescription not found.");
        }
        return prescription;
    }

    public Prescription createPrescription(Prescription input) {
        validate(input);
        input.setId(null);
        input.setCreatedAt(null);
        for (PrescriptionItem item : input.getItems()) {
            item.setPrescription(input);
        }
        return prescriptionDAO.save(input);
    }

    public Prescription updatePrescription(Prescription input) {
        if (input.getId() == null) {
            throw new IllegalArgumentException("Prescription id is missing.");
        }
        getPrescription(input.getId());
        validate(input);
        return prescriptionDAO.update(input);
    }

    public void deletePrescription(Long id) {
        getPrescription(id);
        prescriptionDAO.delete(id);
    }

    private void validate(Prescription input) {
        if (input == null) {
            throw new IllegalArgumentException("Prescription details are missing.");
        }
        if (input.getPatient() == null || input.getPatient().getId() == null) {
            throw new IllegalArgumentException("Please select a patient.");
        }
        if (input.getDoctor() == null || input.getDoctor().getId() == null) {
            throw new IllegalArgumentException("Please select a doctor.");
        }
        Patient patient = patientDAO.findById(input.getPatient().getId());
        if (patient == null) {
            throw new IllegalArgumentException("Selected patient does not exist.");
        }
        Doctor doctor = doctorDAO.findById(input.getDoctor().getId());
        if (doctor == null) {
            throw new IllegalArgumentException("Selected doctor does not exist.");
        }
        if (input.getDiagnosis() == null || input.getDiagnosis().trim().isEmpty()) {
            throw new IllegalArgumentException("Diagnosis is required.");
        }
        List<PrescriptionItem> validItems = new ArrayList<>();
        for (PrescriptionItem item : input.getItems()) {
            if (item == null || item.getMedicineName() == null || item.getMedicineName().trim().isEmpty()) {
                continue;
            }
            item.setMedicineName(item.getMedicineName().trim());
            item.setDosage(clean(item.getDosage()));
            item.setFrequency(clean(item.getFrequency()));
            item.setDuration(clean(item.getDuration()));
            item.setInstructions(clean(item.getInstructions()));
            validItems.add(item);
        }
        if (validItems.isEmpty()) {
            throw new IllegalArgumentException("Add at least one medicine with a name.");
        }
        input.setPatient(patient);
        input.setDoctor(doctor);
        input.setDiagnosis(input.getDiagnosis().trim());
        input.setAdvice(clean(input.getAdvice()));
        input.setItems(validItems);
    }

    private String clean(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
