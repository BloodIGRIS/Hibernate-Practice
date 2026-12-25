package com.smarthospital.servlet;

import com.smarthospital.entity.PatientMedicalRecord;
import com.smarthospital.entity.User;
import com.smarthospital.service.MedicalRecordService;
import com.smarthospital.utility.WebUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/medical-records")
public class MedicalRecordServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final MedicalRecordService medicalRecordService = new MedicalRecordService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String ctx = request.getContextPath();
        try {
            request.setAttribute("records", medicalRecordService.getAllRecords());
            Long patientId = WebUtil.longParam(request, "patientId");
            if (patientId != null) {
                PatientMedicalRecord record = medicalRecordService.getRecordByPatient(patientId);
                request.setAttribute("record", record);
                request.setAttribute("selectedPatient", record.getPatient());
            }
            request.getRequestDispatcher("/views/medicalHistory.jsp").forward(request, response);
        } catch (RuntimeException ex) {
            WebUtil.flashError(request, ex.getMessage());
            response.sendRedirect(ctx + "/medical-records");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String ctx = request.getContextPath();
        Long patientId = WebUtil.longParam(request, "patientId");
        String target = ctx + "/medical-records" + (patientId == null ? "" : "?patientId=" + patientId);
        try {
            User user = (User) request.getSession().getAttribute("loggedInUser");
            PatientMedicalRecord updated = medicalRecordService.updateRecord(
                    patientId,
                    WebUtil.param(request, "allergies"),
                    WebUtil.param(request, "chronicConditions"),
                    WebUtil.param(request, "medicalHistory"),
                    WebUtil.param(request, "familyHistory"),
                    WebUtil.param(request, "notes"),
                    user == null ? "Staff" : user.getFullName());
            WebUtil.flashSuccess(request, "Medical record updated for " + updated.getPatient().getFullName() + ".");
            response.sendRedirect(target);
        } catch (RuntimeException ex) {
            WebUtil.flashError(request, ex.getMessage());
            response.sendRedirect(target);
        }
    }
}
