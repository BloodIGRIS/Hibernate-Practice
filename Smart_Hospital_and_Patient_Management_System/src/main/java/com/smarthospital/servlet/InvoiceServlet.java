package com.smarthospital.servlet;

import com.smarthospital.entity.Invoice;
import com.smarthospital.entity.Patient;
import com.smarthospital.service.BillingService;
import com.smarthospital.service.DashboardService;
import com.smarthospital.service.PatientService;
import com.smarthospital.utility.WebUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

@WebServlet("/invoices")
public class InvoiceServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final BillingService billingService = new BillingService();
    private final PatientService patientService = new PatientService();
    private final DashboardService dashboardService = new DashboardService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String ctx = request.getContextPath();
        String action = WebUtil.param(request, "action");
        try {
            loadList(request, WebUtil.param(request, "keyword"), WebUtil.param(request, "status"));
            if ("new".equals(action)) {
                request.setAttribute("showForm", true);
                request.setAttribute("patients", patientService.getAllPatients());
            }
            request.getRequestDispatcher("/views/invoices.jsp").forward(request, response);
        } catch (RuntimeException ex) {
            WebUtil.flashError(request, ex.getMessage());
            response.sendRedirect(ctx + "/invoices");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String ctx = request.getContextPath();
        String action = WebUtil.param(request, "action");
        Invoice input = null;
        try {
            if ("create".equals(action)) {
                input = readInvoice(request);
                Invoice saved = billingService.createInvoice(input);
                WebUtil.flashSuccess(request, "Invoice " + saved.getInvoiceNumber() + " created for "
                        + saved.getPatient().getFullName() + " with total Rs. " + saved.getTotalAmount() + ".");
                response.sendRedirect(ctx + "/invoices");
            } else if ("cancel".equals(action)) {
                Invoice cancelled = billingService.cancelInvoice(WebUtil.longParam(request, "id"));
                WebUtil.flashSuccess(request, "Invoice " + cancelled.getInvoiceNumber() + " cancelled.");
                response.sendRedirect(ctx + "/invoices");
            } else if ("delete".equals(action)) {
                billingService.deleteInvoice(WebUtil.longParam(request, "id"));
                WebUtil.flashSuccess(request, "Invoice deleted.");
                response.sendRedirect(ctx + "/invoices");
            } else {
                response.sendRedirect(ctx + "/invoices");
            }
        } catch (RuntimeException ex) {
            if ("create".equals(action)) {
                if (input == null) {
                    input = new Invoice();
                }
                request.setAttribute("invoice", input);
                request.setAttribute("showForm", true);
                request.setAttribute("patients", patientService.getAllPatients());
                request.setAttribute("error", ex.getMessage());
                try {
                    loadList(request, "", "");
                } catch (RuntimeException ignored) {
                    // list may stay empty; the form error is still shown
                }
                request.getRequestDispatcher("/views/invoices.jsp").forward(request, response);
            } else {
                WebUtil.flashError(request, ex.getMessage());
                response.sendRedirect(ctx + "/invoices");
            }
        }
    }

    private void loadList(HttpServletRequest request, String keyword, String status) {
        request.setAttribute("keyword", keyword);
        request.setAttribute("status", status);
        request.setAttribute("invoices", billingService.searchInvoices(keyword, status));
        request.setAttribute("stats", dashboardService.getDashboardStats());
    }

    private Invoice readInvoice(HttpServletRequest request) {
        Invoice invoice = new Invoice();
        Long patientId = WebUtil.longParam(request, "patientId");
        if (patientId != null) {
            Patient patient = new Patient();
            patient.setId(patientId);
            invoice.setPatient(patient);
        }
        String issueDate = WebUtil.param(request, "issueDate");
        if (!issueDate.isEmpty()) {
            invoice.setIssueDate(parseDate(issueDate, "issue date"));
        }
        String dueDate = WebUtil.param(request, "dueDate");
        if (!dueDate.isEmpty()) {
            invoice.setDueDate(parseDate(dueDate, "due date"));
        }
        invoice.setConsultationFee(parseAmount(WebUtil.param(request, "consultationFee"), "Consultation fee"));
        invoice.setMedicineCharges(parseAmount(WebUtil.param(request, "medicineCharges"), "Medicine charges"));
        invoice.setOtherCharges(parseAmount(WebUtil.param(request, "otherCharges"), "Other charges"));
        invoice.setDiscount(parseAmount(WebUtil.param(request, "discount"), "Discount"));
        invoice.setNotes(WebUtil.param(request, "notes"));
        return invoice;
    }

    private LocalDate parseDate(String value, String label) {
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Please enter a valid " + label + ".");
        }
    }

    private BigDecimal parseAmount(String value, String label) {
        if (value == null || value.isEmpty()) {
            return BigDecimal.ZERO;
        }
        try {
            BigDecimal amount = new BigDecimal(value);
            if (amount.scale() > 2) {
                throw new IllegalArgumentException(label + " can have at most 2 decimal places.");
            }
            return amount;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(label + " must be a valid amount.");
        }
    }
}
