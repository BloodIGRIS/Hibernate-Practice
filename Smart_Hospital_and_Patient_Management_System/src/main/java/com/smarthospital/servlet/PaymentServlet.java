package com.smarthospital.servlet;

import com.smarthospital.entity.Payment;
import com.smarthospital.entity.User;
import com.smarthospital.service.BillingService;
import com.smarthospital.utility.WebUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;

@WebServlet("/payments")
public class PaymentServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final BillingService billingService = new BillingService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String ctx = request.getContextPath();
        try {
            String keyword = WebUtil.param(request, "keyword");
            request.setAttribute("keyword", keyword);
            request.setAttribute("payments", billingService.searchPayments(keyword));
            request.setAttribute("invoices", billingService.getAllInvoices());
            request.setAttribute("selectedInvoiceId", WebUtil.longParam(request, "invoiceId"));
            request.setAttribute("totalCollected", billingService.getTotalCollected());
            request.getRequestDispatcher("/views/payments.jsp").forward(request, response);
        } catch (RuntimeException ex) {
            WebUtil.flashError(request, ex.getMessage());
            response.sendRedirect(ctx + "/payments");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String ctx = request.getContextPath();
        String action = WebUtil.param(request, "action");
        try {
            if ("create".equals(action)) {
                Long invoiceId = WebUtil.longParam(request, "invoiceId");
                BigDecimal amount = parseAmount(WebUtil.param(request, "amount"));
                User user = (User) request.getSession().getAttribute("loggedInUser");
                Payment saved = billingService.recordPayment(
                        invoiceId,
                        amount,
                        WebUtil.param(request, "paymentMethod"),
                        WebUtil.param(request, "transactionReference"),
                        WebUtil.param(request, "notes"),
                        user == null ? "Staff" : user.getFullName());
                WebUtil.flashSuccess(request, "Payment of Rs. " + saved.getAmount() + " recorded for invoice "
                        + saved.getInvoice().getInvoiceNumber() + ".");
                response.sendRedirect(ctx + "/payments");
            } else if ("delete".equals(action)) {
                billingService.deletePayment(WebUtil.longParam(request, "id"));
                WebUtil.flashSuccess(request, "Payment removed and the invoice balance was restored.");
                response.sendRedirect(ctx + "/payments");
            } else {
                response.sendRedirect(ctx + "/payments");
            }
        } catch (RuntimeException ex) {
            if ("create".equals(action)) {
                request.setAttribute("error", ex.getMessage());
                try {
                    request.setAttribute("payments", billingService.searchPayments(""));
                    request.setAttribute("invoices", billingService.getAllInvoices());
                    request.setAttribute("totalCollected", billingService.getTotalCollected());
                } catch (RuntimeException ignored) {
                    // the error message is still shown
                }
                request.setAttribute("selectedInvoiceId", WebUtil.longParam(request, "invoiceId"));
                request.setAttribute("keyword", "");
                request.getRequestDispatcher("/views/payments.jsp").forward(request, response);
            } else {
                WebUtil.flashError(request, ex.getMessage());
                response.sendRedirect(ctx + "/payments");
            }
        }
    }

    private BigDecimal parseAmount(String value) {
        if (value == null || value.isEmpty()) {
            throw new IllegalArgumentException("Please enter the payment amount.");
        }
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Payment amount must be a valid number.");
        }
    }
}
