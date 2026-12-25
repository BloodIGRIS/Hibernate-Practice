package com.smarthospital.service;

import com.smarthospital.dao.DepartmentDAO;
import com.smarthospital.dao.DoctorDAO;
import com.smarthospital.daoimpl.DepartmentDAOImpl;
import com.smarthospital.daoimpl.DoctorDAOImpl;
import com.smarthospital.entity.Department;
import com.smarthospital.entity.Doctor;
import com.smarthospital.entity.Specialization;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

/**
 * Business logic for doctors, their department and their specializations.
 */
public class DoctorService {

    private final DoctorDAO doctorDAO = new DoctorDAOImpl();
    private final DepartmentDAO departmentDAO = new DepartmentDAOImpl();

    public List<Doctor> getAllDoctors() {
        return doctorDAO.findAll();
    }

    public List<Doctor> searchDoctors(String keyword, Long departmentId, Long specializationId) {
        return doctorDAO.search(keyword, departmentId, specializationId);
    }

    public List<Department> getDepartments() {
        return departmentDAO.findAll();
    }

    public List<Specialization> getSpecializations() {
        return doctorDAO.findAllSpecializations();
    }

    public Doctor getDoctor(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Doctor id is missing.");
        }
        Doctor doctor = doctorDAO.findById(id);
        if (doctor == null) {
            throw new IllegalArgumentException("Doctor not found.");
        }
        return doctor;
    }

    public Doctor createDoctor(Doctor doctor, List<Long> specializationIds) {
        validate(doctor);
        doctor.setId(null);
        doctor.setDoctorCode(doctorDAO.nextDoctorCode());
        doctor.setSpecializations(new LinkedHashSet<>(
                doctorDAO.findSpecializationsByIds(specializationIds == null ? new ArrayList<>() : specializationIds)));
        return doctorDAO.save(doctor);
    }

    public Doctor updateDoctor(Doctor doctor, List<Long> specializationIds) {
        if (doctor.getId() == null) {
            throw new IllegalArgumentException("Doctor id is missing.");
        }
        validate(doctor);
        Doctor existing = getDoctor(doctor.getId());
        existing.setFirstName(doctor.getFirstName());
        existing.setLastName(doctor.getLastName());
        existing.setGender(doctor.getGender());
        existing.setPhone(doctor.getPhone());
        existing.setEmail(doctor.getEmail());
        existing.setQualification(doctor.getQualification());
        existing.setExperienceYears(doctor.getExperienceYears());
        existing.setConsultationFee(doctor.getConsultationFee());
        existing.setAvailableDays(doctor.getAvailableDays());
        existing.setAvailableFrom(doctor.getAvailableFrom());
        existing.setAvailableTo(doctor.getAvailableTo());
        existing.setStatus(doctor.getStatus());
        existing.setDepartment(doctor.getDepartment());
        existing.setSpecializations(new LinkedHashSet<>(
                doctorDAO.findSpecializationsByIds(specializationIds == null ? new ArrayList<>() : specializationIds)));
        return doctorDAO.update(existing);
    }

    public void deleteDoctor(Long id) {
        Doctor doctor = getDoctor(id);
        if (doctorDAO.hasAppointments(id)) {
            throw new IllegalStateException("Cannot delete " + doctor.getFullName()
                    + " because appointments are linked to this doctor. Set the status to On Leave instead.");
        }
        doctorDAO.delete(id);
    }

    private void validate(Doctor doctor) {
        if (doctor == null) {
            throw new IllegalArgumentException("Doctor details are missing.");
        }
        doctor.setFirstName(clean(doctor.getFirstName()));
        doctor.setLastName(clean(doctor.getLastName()));
        if (doctor.getFirstName() == null || doctor.getLastName() == null) {
            throw new IllegalArgumentException("First name and last name are required.");
        }
        if (doctor.getDepartment() == null || doctor.getDepartment().getId() == null) {
            throw new IllegalArgumentException("Please select a department.");
        }
        Department department = departmentDAO.findById(doctor.getDepartment().getId());
        if (department == null) {
            throw new IllegalArgumentException("Selected department does not exist.");
        }
        doctor.setDepartment(department);
        if (doctor.getConsultationFee() == null || doctor.getConsultationFee().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Consultation fee must be zero or more.");
        }
        if (doctor.getExperienceYears() != null && doctor.getExperienceYears() < 0) {
            throw new IllegalArgumentException("Experience cannot be negative.");
        }
        if (doctor.getAvailableFrom() != null && doctor.getAvailableTo() != null
                && doctor.getAvailableTo().isBefore(doctor.getAvailableFrom())) {
            throw new IllegalArgumentException("Availability end time must be after the start time.");
        }
        if (doctor.getPhone() != null && !doctor.getPhone().isBlank()
                && !doctor.getPhone().trim().matches("^[0-9+\\- ]{7,15}$")) {
            throw new IllegalArgumentException("Please enter a valid phone number.");
        }
        if (doctor.getEmail() != null && !doctor.getEmail().isBlank()
                && !doctor.getEmail().trim().matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
        if (doctor.getStatus() == null || !List.of("ACTIVE", "ON_LEAVE").contains(doctor.getStatus())) {
            doctor.setStatus("ACTIVE");
        }
        doctor.setPhone(clean(doctor.getPhone()));
        doctor.setEmail(clean(doctor.getEmail()));
        doctor.setQualification(clean(doctor.getQualification()));
        doctor.setAvailableDays(clean(doctor.getAvailableDays()));
    }

    private String clean(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
