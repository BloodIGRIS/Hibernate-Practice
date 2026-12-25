package com.smarthospital.servlet;

import com.smarthospital.entity.Appointment;
import com.smarthospital.entity.Doctor;
import com.smarthospital.entity.Patient;
import com.smarthospital.service.AppointmentService;
import com.smarthospital.service.DoctorService;
import com.smarthospital.service.PatientService;
import com.smarthospital.utility.WebUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

@WebServlet("/appointments")
public class AppointmentServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final AppointmentService appointmentService = new AppointmentService();
    private final PatientService patientService = new PatientService();
    private final DoctorService doctorService = new DoctorService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String ctx = request.getContextPath();
        String action = WebUtil.param(request, "action");
        if (action.isEmpty()) {
            action = "list";
        }
        try {
            if ("new".equals(action)) {
                prepareForm(request, null);
                request.getRequestDispatcher("/views/addAppointment.jsp").forward(request, response);
            } else if ("edit".equals(action)) {
                Appointment appointment = appointmentService.getAppointment(WebUtil.longParam(request, "id"));
                prepareForm(request, appointment);
                request.getRequestDispatcher("/views/addAppointment.jsp").forward(request, response);
            } else {
                String keyword = WebUtil.param(request, "keyword");
                String status = WebUtil.param(request, "status");
                String dateText = WebUtil.param(request, "date");
                LocalDate date = parseDateQuietly(dateText);
                request.setAttribute("keyword", keyword);
                request.setAttribute("status", status);
                request.setAttribute("dateText", date == null ? "" : date.toString());
                request.setAttribute("appointments", appointmentService.searchAppointments(keyword, status, date));
                request.getRequestDispatcher("/views/appointments.jsp").forward(request, response);
            }
        } catch (RuntimeException ex) {
            WebUtil.flashError(request, ex.getMessage());
            response.sendRedirect(ctx + "/appointments");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String ctx = request.getContextPath();
        String action = WebUtil.param(request, "action");
        Appointment input = null;
        try {
            if ("create".equals(action) || "update".equals(action)) {
                input = readAppointment(request);
                if ("create".equals(action)) {
                    if ("new".equalsIgnoreCase(WebUtil.param(request, "patientMode"))) {
                        // First-time patient: register them inline, book the slot, and undo the
                        // patient if the doctor/slot validation rejects the appointment.
                        Patient newPatient = readNewPatient(request);
                        Patient created = patientService.registerPatient(newPatient,
                                WebUtil.param(request, "allergies"), WebUtil.param(request, "chronicConditions"),
                                null, null, null);
                        input.setPatient(created);
                        Appointment saved;
                        try {
                            saved = appointmentService.bookAppointment(input);
                        } catch (RuntimeException ex) {
                            try {
                                patientService.deletePatient(created.getId());
                            } catch (RuntimeException cleanupEx) {
                                getServletContext().log("Could not roll back first-time patient "
                                        + created.getPatientCode() + " after a failed booking", cleanupEx);
                            }
                            input.setPatient(null);
                            throw ex;
                        }
                        WebUtil.flashSuccess(request, "New patient " + created.getFullName()
                                + " (" + created.getPatientCode() + ") registered and appointment booked with "
                                + saved.getDoctor().getFullName() + " on "
                                + saved.getAppointmentDateText() + " at " + saved.getAppointmentTimeText() + ".");
                    } else {
                        Appointment saved = appointmentService.bookAppointment(input);
                        WebUtil.flashSuccess(request, "Appointment booked for " + saved.getPatient().getFullName()
                                + " with " + saved.getDoctor().getFullName() + " on "
                                + saved.getAppointmentDateText() + " at " + saved.getAppointmentTimeText() + ".");
                    }
                } else {
                    Long id = WebUtil.longParam(request, "id");
                    input.setId(id);
                    Appointment updated = appointmentService.updateAppointment(input);
                    WebUtil.flashSuccess(request, "Appointment " + updated.getCode() + " updated.");
                }
                response.sendRedirect(ctx + "/appointments");
                return;
            }
            Long id = WebUtil.longParam(request, "id");
            if ("complete".equals(action)) {
                appointmentService.completeAppointment(id);
                WebUtil.flashSuccess(request, "Appointment marked as completed.");
                response.sendRedirect(ctx + "/appointments");
            } else if ("cancel".equals(action)) {
                appointmentService.cancelAppointment(id);
                WebUtil.flashSuccess(request, "Appointment cancelled.");
                response.sendRedirect(ctx + "/appointments");
            } else if ("delete".equals(action)) {
                appointmentService.deleteAppointment(id);
                WebUtil.flashSuccess(request, "Appointment deleted.");
                response.sendRedirect(ctx + "/appointments");
            } else {
                response.sendRedirect(ctx + "/appointments");
            }
        } catch (RuntimeException ex) {
            if ("create".equals(action) || "update".equals(action)) {
                if (input == null) {
                    input = new Appointment();
                }
                if ("update".equals(action) && input.getId() == null) {
                    input.setId(WebUtil.longParam(request, "id"));
                }
                prepareForm(request, input);
                request.setAttribute("error", ex.getMessage());
                request.getRequestDispatcher("/views/addAppointment.jsp").forward(request, response);
            } else {
                WebUtil.flashError(request, ex.getMessage());
                response.sendRedirect(ctx + "/appointments");
            }
        }
    }

    private void prepareForm(HttpServletRequest request, Appointment appointment) {
        request.setAttribute("appointment", appointment);
        request.setAttribute("patients", patientService.getAllPatients());
        request.setAttribute("doctors", doctorService.getAllDoctors());
    }

    private Appointment readAppointment(HttpServletRequest request) {
        Appointment appointment = new Appointment();
        Long patientId = WebUtil.longParam(request, "patientId");
        if (patientId != null) {
            Patient patient = new Patient();
            patient.setId(patientId);
            appointment.setPatient(patient);
        }
        Long doctorId = WebUtil.longParam(request, "doctorId");
        if (doctorId != null) {
            Doctor doctor = new Doctor();
            doctor.setId(doctorId);
            appointment.setDoctor(doctor);
        }
        String date = WebUtil.param(request, "appointmentDate");
        if (!date.isEmpty()) {
            try {
                appointment.setAppointmentDate(LocalDate.parse(date));
            } catch (DateTimeParseException ex) {
                throw new IllegalArgumentException("Please enter a valid appointment date.");
            }
        }
        String time = WebUtil.param(request, "appointmentTime");
        if (!time.isEmpty()) {
            try {
                appointment.setAppointmentTime(LocalTime.parse(time));
            } catch (DateTimeParseException ex) {
                throw new IllegalArgumentException("Please enter a valid appointment time.");
            }
        }
        appointment.setReason(WebUtil.param(request, "reason"));
        appointment.setNotes(WebUtil.param(request, "notes"));
        return appointment;
    }

    private Patient readNewPatient(HttpServletRequest request) {
        Patient patient = new Patient();
        patient.setFirstName(WebUtil.param(request, "firstName"));
        patient.setLastName(WebUtil.param(request, "lastName"));
        patient.setGender(WebUtil.param(request, "gender"));
        String dateOfBirth = WebUtil.param(request, "dateOfBirth");
        if (dateOfBirth.isEmpty()) {
            throw new IllegalArgumentException("Date of birth is required.");
        }
        try {
            patient.setDateOfBirth(LocalDate.parse(dateOfBirth));
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Please enter a valid date of birth.");
        }
        patient.setPhone(WebUtil.param(request, "phone"));
        patient.setEmail(WebUtil.param(request, "email"));
        patient.setAddress(WebUtil.param(request, "address"));
        patient.setBloodGroup(WebUtil.param(request, "bloodGroup"));
        patient.setEmergencyContactName(WebUtil.param(request, "emergencyContactName"));
        patient.setEmergencyContactPhone(WebUtil.param(request, "emergencyContactPhone"));
        patient.setActive(true);
        return patient;
    }

    private LocalDate parseDateQuietly(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }
}
