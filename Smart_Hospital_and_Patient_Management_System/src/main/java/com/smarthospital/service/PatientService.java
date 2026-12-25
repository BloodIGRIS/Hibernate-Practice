package com.smarthospital.service;

import com.smarthospital.dao.PatientDAO;
import com.smarthospital.daoimpl.PatientDAOImpl;
import com.smarthospital.entity.Patient;
import com.smarthospital.entity.PatientMedicalRecord;

import java.time.LocalDate;
import java.util.List;

/**
 * Business logic for patient registration and management.
 */
public class PatientService {

    private final PatientDAO patientDAO = new PatientDAOImpl();

    public List<Patient> getAllPatients() {
        return patientDAO.findAll();
    }

    public List<Patient> searchPatients(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return patientDAO.findAll();
        }
        return patientDAO.search(keyword.trim());
    }

    public List<Patient> getRecentPatients(int limit) {
        return patientDAO.findRecent(limit);
    }

    public Patient getPatient(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Patient id is missing.");
        }
        Patient patient = patientDAO.findById(id);
        if (patient == null) {
            throw new IllegalArgumentException("Patient not found.");
        }
        return patient;
    }

    /**
     * Registers a new patient together with an empty medical record (one-to-one).
     */
    public Patient registerPatient(Patient patient, String allergies, String chronicConditions,
                                   String medicalHistory, String familyHistory, String notes) {
        validate(patient);
        patient.setId(null);
        patient.setPatientCode(patientDAO.nextPatientCode());
        patient.setRegisteredAt(null);

        PatientMedicalRecord record = new PatientMedicalRecord();
        record.setAllergies(clean(allergies));
        record.setChronicConditions(clean(chronicConditions));
        record.setMedicalHistory(clean(medicalHistory));
        record.setFamilyHistory(clean(familyHistory));
        record.setNotes(clean(notes));
        record.setUpdatedBy("Registration desk");
        record.setPatient(patient);
        patient.setMedicalRecord(record);

        return patientDAO.save(patient);
    }

    public Patient updatePatient(Patient input) {
        if (input.getId() == null) {
            throw new IllegalArgumentException("Patient id is missing.");
        }
        validate(input);
        Patient existing = getPatient(input.getId());
        existing.setFirstName(input.getFirstName());
        existing.setLastName(input.getLastName());
        existing.setGender(input.getGender());
        existing.setDateOfBirth(input.getDateOfBirth());
        existing.setPhone(input.getPhone());
        existing.setEmail(clean(input.getEmail()));
        existing.setAddress(clean(input.getAddress()));
        existing.setBloodGroup(clean(input.getBloodGroup()));
        existing.setEmergencyContactName(clean(input.getEmergencyContactName()));
        existing.setEmergencyContactPhone(clean(input.getEmergencyContactPhone()));
        existing.setActive(input.isActive());
        return patientDAO.update(existing);
    }

    public void deletePatient(Long id) {
        Patient patient = getPatient(id);
        if (patientDAO.hasDependentRecords(id)) {
            throw new IllegalStateException("Cannot delete " + patient.getFullName()
                    + " because appointments, prescriptions or invoices are linked to this patient. "
                    + "Mark the patient inactive instead.");
        }
        patientDAO.delete(id);
    }

    private void validate(Patient patient) {
        if (patient == null) {
            throw new IllegalArgumentException("Patient details are missing.");
        }
        patient.setFirstName(clean(patient.getFirstName()));
        patient.setLastName(clean(patient.getLastName()));
        if (patient.getFirstName() == null || patient.getLastName() == null) {
            throw new IllegalArgumentException("First name and last name are required.");
        }
        if (patient.getGender() == null || !List.of("Male", "Female", "Other").contains(patient.getGender())) {
            throw new IllegalArgumentException("Please select a valid gender.");
        }
        if (patient.getDateOfBirth() == null) {
            throw new IllegalArgumentException("Date of birth is required.");
        }
        if (patient.getDateOfBirth().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Date of birth cannot be in the future.");
        }
        if (patient.getPhone() == null || !patient.getPhone().matches("^[0-9+\\- ]{7,15}$")) {
            throw new IllegalArgumentException("Please enter a valid phone number (7-15 digits).");
        }
        patient.setPhone(patient.getPhone().trim());
        if (patient.getEmail() != null && !patient.getEmail().isEmpty()
                && !patient.getEmail().matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
        if (patient.getEmergencyContactPhone() != null && !patient.getEmergencyContactPhone().isEmpty()
                && !patient.getEmergencyContactPhone().matches("^[0-9+\\- ]{7,15}$")) {
            throw new IllegalArgumentException("Emergency contact phone number is not valid.");
        }
    }

    private String clean(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
