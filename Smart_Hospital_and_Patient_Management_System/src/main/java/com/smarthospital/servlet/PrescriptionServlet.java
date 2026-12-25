package com.smarthospital.servlet;

import com.smarthospital.entity.Doctor;
import com.smarthospital.entity.Patient;
import com.smarthospital.entity.Prescription;
import com.smarthospital.entity.PrescriptionItem;
import com.smarthospital.service.DoctorService;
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
import java.util.ArrayList;
import java.util.List;

@WebServlet("/prescriptions")
public class PrescriptionServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final PrescriptionService prescriptionService = new PrescriptionService();
    private final PatientService patientService = new PatientService();
    private final DoctorService doctorService = new DoctorService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String ctx = request.getContextPath();
        String action = WebUtil.param(request, "action");
        try {
            if ("new".equals(action)) {
                Prescription blank = new Prescription();
                blank.addItem(new PrescriptionItem());
                showForm(request, blank, "create");
                request.getRequestDispatcher("/views/prescriptions.jsp").forward(request, response);
            } else if ("print".equals(action)) {
                Prescription prescription = prescriptionService.getPrescription(WebUtil.longParam(request, "id"));
                request.setAttribute("prescription", prescription);
                request.getRequestDispatcher("/views/printPrescription.jsp").forward(request, response);
            } else if ("edit".equals(action)) {
                Prescription prescription = prescriptionService.getPrescription(WebUtil.longParam(request, "id"));
                if (prescription.getItems().isEmpty()) {
                    prescription.addItem(new PrescriptionItem());
                }
                showForm(request, prescription, "update");
                request.getRequestDispatcher("/views/prescriptions.jsp").forward(request, response);
            } else {
                String keyword = WebUtil.param(request, "keyword");
                request.setAttribute("keyword", keyword);
                request.setAttribute("prescriptions", prescriptionService.searchPrescriptions(keyword));
                request.setAttribute("showForm", false);
                request.getRequestDispatcher("/views/prescriptions.jsp").forward(request, response);
            }
        } catch (RuntimeException ex) {
            WebUtil.flashError(request, ex.getMessage());
            response.sendRedirect(ctx + "/prescriptions");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String ctx = request.getContextPath();
        String action = WebUtil.param(request, "action");
        Prescription input = null;
        try {
            if ("create".equals(action) || "update".equals(action)) {
                input = readPrescription(request);
                if ("create".equals(action)) {
                    Prescription saved = prescriptionService.createPrescription(input);
                    WebUtil.flashSuccess(request, "Prescription " + saved.getCode() + " saved for "
                            + saved.getPatient().getFullName() + ".");
                } else {
                    Long id = WebUtil.longParam(request, "id");
                    input.setId(id);
                    Prescription updated = prescriptionService.updatePrescription(input);
                    WebUtil.flashSuccess(request, "Prescription " + updated.getCode() + " updated.");
                }
                response.sendRedirect(ctx + "/prescriptions");
                return;
            }
            if ("delete".equals(action)) {
                prescriptionService.deletePrescription(WebUtil.longParam(request, "id"));
                WebUtil.flashSuccess(request, "Prescription deleted.");
                response.sendRedirect(ctx + "/prescriptions");
                return;
            }
            response.sendRedirect(ctx + "/prescriptions");
        } catch (RuntimeException ex) {
            if ("create".equals(action) || "update".equals(action)) {
                if (input == null) {
                    input = new Prescription();
                }
                if ("update".equals(action) && input.getId() == null) {
                    input.setId(WebUtil.longParam(request, "id"));
                }
                if (input.getItems().isEmpty()) {
                    input.addItem(new PrescriptionItem());
                }
                showForm(request, input, action);
                request.setAttribute("error", ex.getMessage());
                request.getRequestDispatcher("/views/prescriptions.jsp").forward(request, response);
            } else {
                WebUtil.flashError(request, ex.getMessage());
                response.sendRedirect(ctx + "/prescriptions");
            }
        }
    }

    private void showForm(HttpServletRequest request, Prescription prescription, String formAction) {
        request.setAttribute("prescription", prescription);
        request.setAttribute("formAction", formAction);
        request.setAttribute("showForm", true);
        request.setAttribute("patients", patientService.getAllPatients());
        request.setAttribute("doctors", doctorService.getAllDoctors());
    }

    private Prescription readPrescription(HttpServletRequest request) {
        Prescription prescription = new Prescription();
        Long patientId = WebUtil.longParam(request, "patientId");
        if (patientId != null) {
            Patient patient = new Patient();
            patient.setId(patientId);
            prescription.setPatient(patient);
        }
        Long doctorId = WebUtil.longParam(request, "doctorId");
        if (doctorId != null) {
            Doctor doctor = new Doctor();
            doctor.setId(doctorId);
            prescription.setDoctor(doctor);
        }
        prescription.setDiagnosis(WebUtil.param(request, "diagnosis"));
        prescription.setAdvice(WebUtil.param(request, "advice"));
        String followUp = WebUtil.param(request, "followUpDate");
        if (!followUp.isEmpty()) {
            try {
                prescription.setFollowUpDate(LocalDate.parse(followUp));
            } catch (DateTimeParseException ex) {
                throw new IllegalArgumentException("Please enter a valid follow-up date.");
            }
        }

        String[] names = request.getParameterValues("medicineName");
        String[] dosages = request.getParameterValues("dosage");
        String[] frequencies = request.getParameterValues("frequency");
        String[] durations = request.getParameterValues("duration");
        String[] instructions = request.getParameterValues("instructions");
        List<PrescriptionItem> items = new ArrayList<>();
        if (names != null) {
            for (int i = 0; i < names.length; i++) {
                String name = names[i] == null ? "" : names[i].trim();
                String dosage = valueAt(dosages, i);
                String frequency = valueAt(frequencies, i);
                String duration = valueAt(durations, i);
                String instruction = valueAt(instructions, i);
                if (name.isEmpty() && dosage.isEmpty() && frequency.isEmpty()
                        && duration.isEmpty() && instruction.isEmpty()) {
                    continue;
                }
                PrescriptionItem item = new PrescriptionItem();
                item.setMedicineName(name);
                item.setDosage(dosage);
                item.setFrequency(frequency);
                item.setDuration(duration);
                item.setInstructions(instruction);
                items.add(item);
            }
        }
        prescription.setItems(items);
        return prescription;
    }

    private String valueAt(String[] values, int index) {
        if (values == null || index >= values.length || values[index] == null) {
            return "";
        }
        return values[index].trim();
    }
}
