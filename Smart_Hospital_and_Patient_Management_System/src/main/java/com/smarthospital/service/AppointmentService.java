package com.smarthospital.service;

import com.smarthospital.dao.AppointmentDAO;
import com.smarthospital.dao.DoctorDAO;
import com.smarthospital.dao.PatientDAO;
import com.smarthospital.daoimpl.AppointmentDAOImpl;
import com.smarthospital.daoimpl.DoctorDAOImpl;
import com.smarthospital.daoimpl.PatientDAOImpl;
import com.smarthospital.entity.Appointment;
import com.smarthospital.entity.Doctor;
import com.smarthospital.entity.Patient;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Business logic for booking and managing appointments.
 */
public class AppointmentService {

    private static final DateTimeFormatter TIME_TEXT = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH);

    private final AppointmentDAO appointmentDAO = new AppointmentDAOImpl();
    private final DoctorDAO doctorDAO = new DoctorDAOImpl();
    private final PatientDAO patientDAO = new PatientDAOImpl();

    public List<Appointment> getAllAppointments() {
        return appointmentDAO.findAll();
    }

    public List<Appointment> searchAppointments(String keyword, String status, LocalDate date) {
        return appointmentDAO.search(keyword, status, date);
    }

    public List<Appointment> getAppointmentsByPatient(Long patientId) {
        return appointmentDAO.findByPatient(patientId);
    }

    public List<Appointment> getAppointmentsByDoctor(Long doctorId) {
        return appointmentDAO.findByDoctor(doctorId);
    }

    public List<Appointment> getUpcomingAppointments(int limit) {
        return appointmentDAO.findUpcoming(limit);
    }

    public Appointment getAppointment(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Appointment id is missing.");
        }
        Appointment appointment = appointmentDAO.findById(id);
        if (appointment == null) {
            throw new IllegalArgumentException("Appointment not found.");
        }
        return appointment;
    }

    public Appointment bookAppointment(Appointment input) {
        validate(input, null);
        input.setId(null);
        input.setStatus(Appointment.SCHEDULED);
        input.setCreatedAt(null);
        return appointmentDAO.save(input);
    }

    public Appointment updateAppointment(Appointment input) {
        Appointment existing = getAppointment(input.getId());
        if (!Appointment.SCHEDULED.equalsIgnoreCase(existing.getStatus())) {
            throw new IllegalStateException("Only scheduled appointments can be edited.");
        }
        validate(input, existing.getId());
        existing.setPatient(input.getPatient());
        existing.setDoctor(input.getDoctor());
        existing.setAppointmentDate(input.getAppointmentDate());
        existing.setAppointmentTime(input.getAppointmentTime());
        existing.setReason(input.getReason());
        existing.setNotes(input.getNotes());
        existing.setStatus(Appointment.SCHEDULED);
        return appointmentDAO.update(existing);
    }

    public Appointment completeAppointment(Long id) {
        Appointment appointment = getAppointment(id);
        if (!Appointment.SCHEDULED.equalsIgnoreCase(appointment.getStatus())) {
            throw new IllegalStateException("Only scheduled appointments can be marked as completed.");
        }
        appointment.setStatus(Appointment.COMPLETED);
        return appointmentDAO.update(appointment);
    }

    public Appointment cancelAppointment(Long id) {
        Appointment appointment = getAppointment(id);
        if (Appointment.CANCELLED.equalsIgnoreCase(appointment.getStatus())) {
            throw new IllegalStateException("This appointment is already cancelled.");
        }
        if (Appointment.COMPLETED.equalsIgnoreCase(appointment.getStatus())) {
            throw new IllegalStateException("Completed appointments cannot be cancelled.");
        }
        appointment.setStatus(Appointment.CANCELLED);
        return appointmentDAO.update(appointment);
    }

    public void deleteAppointment(Long id) {
        getAppointment(id);
        appointmentDAO.delete(id);
    }

    private void validate(Appointment input, Long excludeId) {
        if (input == null) {
            throw new IllegalArgumentException("Appointment details are missing.");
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
        if (!patient.isActive()) {
            throw new IllegalStateException("The patient record is inactive. Re-activate it before booking.");
        }
        Doctor doctor = doctorDAO.findById(input.getDoctor().getId());
        if (doctor == null) {
            throw new IllegalArgumentException("Selected doctor does not exist.");
        }
        if (input.getAppointmentDate() == null) {
            throw new IllegalArgumentException("Appointment date is required.");
        }
        if (input.getAppointmentTime() == null) {
            throw new IllegalArgumentException("Appointment time is required.");
        }
        if (excludeId == null && input.getAppointmentDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Appointment date cannot be in the past.");
        }
        if (!"ACTIVE".equalsIgnoreCase(doctor.getStatus())) {
            throw new IllegalStateException(doctor.getFullName() + " is currently on leave and not accepting appointments.");
        }
        LocalTime time = input.getAppointmentTime();
        if (doctor.getAvailableFrom() != null && doctor.getAvailableTo() != null
                && (time.isBefore(doctor.getAvailableFrom()) || !time.isBefore(doctor.getAvailableTo()))) {
            throw new IllegalArgumentException(doctor.getFullName() + " consults between "
                    + doctor.getAvailableFrom().format(TIME_TEXT) + " and "
                    + doctor.getAvailableTo().format(TIME_TEXT) + ". Please pick a slot in that window.");
        }
        if (appointmentDAO.hasConflict(doctor.getId(), input.getAppointmentDate(), time, excludeId)) {
            throw new IllegalStateException(doctor.getFullName() + " already has an appointment on "
                    + input.getAppointmentDate() + " at " + time.format(TIME_TEXT) + ".");
        }
        input.setPatient(patient);
        input.setDoctor(doctor);
        input.setReason(clean(input.getReason()));
        input.setNotes(clean(input.getNotes()));
    }

    private String clean(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
