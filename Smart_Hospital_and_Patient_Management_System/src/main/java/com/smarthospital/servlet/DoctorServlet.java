package com.smarthospital.servlet;

import com.smarthospital.entity.Department;
import com.smarthospital.entity.Doctor;
import com.smarthospital.service.DoctorService;
import com.smarthospital.utility.WebUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

@WebServlet("/doctors")
public class DoctorServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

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
                prepareForm(request, null, new HashSet<>());
                request.getRequestDispatcher("/views/addDoctor.jsp").forward(request, response);
            } else if ("edit".equals(action)) {
                Doctor doctor = doctorService.getDoctor(WebUtil.longParam(request, "id"));
                HashSet<Long> selected = new HashSet<>();
                doctor.getSpecializations().forEach(s -> selected.add(s.getId()));
                prepareForm(request, doctor, selected);
                request.getRequestDispatcher("/views/addDoctor.jsp").forward(request, response);
            } else {
                String keyword = WebUtil.param(request, "keyword");
                Long departmentId = WebUtil.longParam(request, "departmentId");
                Long specializationId = WebUtil.longParam(request, "specializationId");
                request.setAttribute("keyword", keyword);
                request.setAttribute("departmentId", departmentId);
                request.setAttribute("specializationId", specializationId);
                request.setAttribute("doctors", doctorService.searchDoctors(keyword, departmentId, specializationId));
                request.setAttribute("departments", doctorService.getDepartments());
                request.setAttribute("specializations", doctorService.getSpecializations());
                request.getRequestDispatcher("/views/doctors.jsp").forward(request, response);
            }
        } catch (RuntimeException ex) {
            WebUtil.flashError(request, ex.getMessage());
            response.sendRedirect(ctx + "/doctors");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String ctx = request.getContextPath();
        String action = WebUtil.param(request, "action");
        Doctor input = null;
        List<Long> specializationIds = new ArrayList<>();
        try {
            if ("create".equals(action) || "update".equals(action)) {
                input = readDoctor(request);
                specializationIds = readSpecializationIds(request);
                if ("create".equals(action)) {
                    Doctor saved = doctorService.createDoctor(input, specializationIds);
                    WebUtil.flashSuccess(request, saved.getFullName() + " added successfully with code "
                            + saved.getDoctorCode() + ".");
                } else {
                    input.setId(WebUtil.longParam(request, "id"));
                    Doctor updated = doctorService.updateDoctor(input, specializationIds);
                    WebUtil.flashSuccess(request, updated.getFullName() + " updated successfully.");
                }
                response.sendRedirect(ctx + "/doctors");
                return;
            }
            if ("delete".equals(action)) {
                doctorService.deleteDoctor(WebUtil.longParam(request, "id"));
                WebUtil.flashSuccess(request, "Doctor removed successfully.");
                response.sendRedirect(ctx + "/doctors");
                return;
            }
            response.sendRedirect(ctx + "/doctors");
        } catch (RuntimeException ex) {
            if ("create".equals(action) || "update".equals(action)) {
                if (input == null) {
                    input = new Doctor();
                }
                if ("update".equals(action) && input.getId() == null) {
                    input.setId(WebUtil.longParam(request, "id"));
                }
                prepareForm(request, input, new HashSet<>(specializationIds));
                request.setAttribute("error", ex.getMessage());
                request.getRequestDispatcher("/views/addDoctor.jsp").forward(request, response);
            } else {
                WebUtil.flashError(request, ex.getMessage());
                response.sendRedirect(ctx + "/doctors");
            }
        }
    }

    private void prepareForm(HttpServletRequest request, Doctor doctor, HashSet<Long> selectedSpecIds) {
        request.setAttribute("doctor", doctor);
        request.setAttribute("selectedSpecIds", selectedSpecIds);
        request.setAttribute("departments", doctorService.getDepartments());
        request.setAttribute("specializations", doctorService.getSpecializations());
    }

    private Doctor readDoctor(HttpServletRequest request) {
        Doctor doctor = new Doctor();
        doctor.setFirstName(WebUtil.param(request, "firstName"));
        doctor.setLastName(WebUtil.param(request, "lastName"));
        doctor.setGender(WebUtil.param(request, "gender"));
        doctor.setPhone(WebUtil.param(request, "phone"));
        doctor.setEmail(WebUtil.param(request, "email"));
        doctor.setQualification(WebUtil.param(request, "qualification"));

        String experience = WebUtil.param(request, "experienceYears");
        if (!experience.isEmpty()) {
            try {
                doctor.setExperienceYears(Integer.valueOf(experience));
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Experience must be a whole number of years.");
            }
        }

        String fee = WebUtil.param(request, "consultationFee");
        if (fee.isEmpty()) {
            doctor.setConsultationFee(BigDecimal.ZERO);
        } else {
            try {
                doctor.setConsultationFee(new BigDecimal(fee));
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Consultation fee must be a valid amount.");
            }
        }

        doctor.setAvailableDays(WebUtil.param(request, "availableDays"));
        doctor.setAvailableFrom(parseTime(WebUtil.param(request, "availableFrom")));
        doctor.setAvailableTo(parseTime(WebUtil.param(request, "availableTo")));

        String status = WebUtil.param(request, "status");
        doctor.setStatus(status.isEmpty() ? "ACTIVE" : status);

        Long departmentId = WebUtil.longParam(request, "departmentId");
        if (departmentId != null) {
            Department department = new Department();
            department.setId(departmentId);
            doctor.setDepartment(department);
        }
        return doctor;
    }

    private LocalTime parseTime(String value) {
        if (value.isEmpty()) {
            return null;
        }
        try {
            return LocalTime.parse(value);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Please enter valid availability times (HH:MM).");
        }
    }

    private List<Long> readSpecializationIds(HttpServletRequest request) {
        List<Long> ids = new ArrayList<>();
        String[] values = request.getParameterValues("specializationIds");
        if (values != null) {
            for (String value : values) {
                try {
                    ids.add(Long.valueOf(value));
                } catch (NumberFormatException ignored) {
                    // ignore malformed checkbox values
                }
            }
        }
        return ids;
    }
}
