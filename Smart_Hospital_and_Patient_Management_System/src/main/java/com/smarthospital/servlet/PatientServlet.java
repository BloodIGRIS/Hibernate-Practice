package com.smarthospital.servlet;

import com.smarthospital.entity.Patient;
import com.smarthospital.service.AppointmentService;
import com.smarthospital.service.BillingService;
import com.smarthospital.service.PatientService;
import com.smarthospital.service.PrescriptionService;
import com.smarthospital.utility.WebUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

@WebServlet("/patients")
public class PatientServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final PatientService patientService = new PatientService();
    private final AppointmentService appointmentService = new AppointmentService();
    private final PrescriptionService prescriptionService = new PrescriptionService();
    private final BillingService billingService = new BillingService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String ctx = request.getContextPath();
        String action = WebUtil.param(request, "action");
        if (action.isEmpty()) {
            action = "list";
        }
        try {
            switch (action) {
                case "new" -> request.getRequestDispatcher("/views/addPatient.jsp").forward(request, response);
                case "view" -> {
                    Long id = WebUtil.longParam(request, "id");
                    Patient patient = patientService.getPatient(id);
                    request.setAttribute("patient", patient);
                    request.setAttribute("appointments", appointmentService.getAppointmentsByPatient(id));
                    request.setAttribute("prescriptions", prescriptionService.getPrescriptionsByPatient(id));
                    request.setAttribute("invoices", billingService.getInvoicesByPatient(id));
                    request.getRequestDispatcher("/views/patientDetails.jsp").forward(request, response);
                }
                case "edit" -> {
                    Long id = WebUtil.longParam(request, "id");
                    request.setAttribute("patient", patientService.getPatient(id));
                    request.getRequestDispatcher("/views/editPatient.jsp").forward(request, response);
                }
                default -> {
                    String keyword = WebUtil.param(request, "keyword");
                    request.setAttribute("keyword", keyword);
                    request.setAttribute("patients", patientService.searchPatients(keyword));
                    request.getRequestDispatcher("/views/patients.jsp").forward(request, response);
                }
            }
        } catch (RuntimeException ex) {
            WebUtil.flashError(request, ex.getMessage());
            response.sendRedirect(ctx + "/patients");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String ctx = request.getContextPath();
        String action = WebUtil.param(request, "action");
        try {
            if ("create".equals(action)) {
                Patient input = readPatient(request);
                Patient saved = patientService.registerPatient(input,
                        WebUtil.param(request, "allergies"),
                        WebUtil.param(request, "chronicConditions"),
                        WebUtil.param(request, "medicalHistory"),
                        WebUtil.param(request, "familyHistory"),
                        WebUtil.param(request, "notes"));
                WebUtil.flashSuccess(request, "Patient " + saved.getFullName()
                        + " registered successfully with code " + saved.getPatientCode() + ".");
                response.sendRedirect(ctx + "/patients?action=view&id=" + saved.getId());
            } else if ("update".equals(action)) {
                Long id = WebUtil.longParam(request, "id");
                Patient input = readPatient(request);
                input.setId(id);
                input.setActive("true".equalsIgnoreCase(WebUtil.param(request, "active")));
                Patient updated = patientService.updatePatient(input);
                WebUtil.flashSuccess(request, "Patient details updated for " + updated.getFullName() + ".");
                response.sendRedirect(ctx + "/patients?action=view&id=" + id);
            } else if ("delete".equals(action)) {
                patientService.deletePatient(WebUtil.longParam(request, "id"));
                WebUtil.flashSuccess(request, "Patient record deleted.");
                response.sendRedirect(ctx + "/patients");
            } else {
                response.sendRedirect(ctx + "/patients");
            }
        } catch (RuntimeException ex) {
            if ("create".equals(action)) {
                request.setAttribute("error", ex.getMessage());
                request.getRequestDispatcher("/views/addPatient.jsp").forward(request, response);
            } else if ("update".equals(action)) {
                request.setAttribute("error", ex.getMessage());
                Long id = WebUtil.longParam(request, "id");
                try {
                    request.setAttribute("patient", patientService.getPatient(id));
                    request.getRequestDispatcher("/views/editPatient.jsp").forward(request, response);
                } catch (RuntimeException notFound) {
                    WebUtil.flashError(request, ex.getMessage());
                    response.sendRedirect(ctx + "/patients");
                }
            } else {
                WebUtil.flashError(request, ex.getMessage());
                response.sendRedirect(ctx + "/patients");
            }
        }
    }

    private Patient readPatient(HttpServletRequest request) {
        Patient patient = new Patient();
        patient.setFirstName(WebUtil.param(request, "firstName"));
        patient.setLastName(WebUtil.param(request, "lastName"));
        patient.setGender(WebUtil.param(request, "gender"));
        String dob = WebUtil.param(request, "dateOfBirth");
        if (!dob.isEmpty()) {
            try {
                patient.setDateOfBirth(LocalDate.parse(dob));
            } catch (DateTimeParseException ex) {
                throw new IllegalArgumentException("Please enter a valid date of birth.");
            }
        }
        patient.setPhone(WebUtil.param(request, "phone"));
        patient.setEmail(WebUtil.param(request, "email"));
        patient.setAddress(WebUtil.param(request, "address"));
        patient.setBloodGroup(WebUtil.param(request, "bloodGroup"));
        patient.setEmergencyContactName(WebUtil.param(request, "emergencyContactName"));
        patient.setEmergencyContactPhone(WebUtil.param(request, "emergencyContactPhone"));
        return patient;
    }
}
