package com.smarthospital.service;

import com.smarthospital.dao.InvoiceDAO;
import com.smarthospital.dao.PaymentDAO;
import com.smarthospital.daoimpl.InvoiceDAOImpl;
import com.smarthospital.daoimpl.PaymentDAOImpl;
import com.smarthospital.entity.Invoice;
import com.smarthospital.entity.Payment;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Billing: invoices and payment records.
 */
public class BillingService {

    private final InvoiceDAO invoiceDAO = new InvoiceDAOImpl();
    private final PaymentDAO paymentDAO = new PaymentDAOImpl();

    /* ------------------------- Invoices ------------------------- */

    public List<Invoice> getAllInvoices() {
        return invoiceDAO.findAll();
    }

    public List<Invoice> searchInvoices(String keyword, String status) {
        return invoiceDAO.search(keyword, status);
    }

    public List<Invoice> getInvoicesByPatient(Long patientId) {
        return invoiceDAO.findByPatient(patientId);
    }

    public List<Invoice> getRecentInvoices(int limit) {
        return invoiceDAO.findRecent(limit);
    }

    public Invoice getInvoice(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Invoice id is missing.");
        }
        Invoice invoice = invoiceDAO.findById(id);
        if (invoice == null) {
            throw new IllegalArgumentException("Invoice not found.");
        }
        return invoice;
    }

    public Invoice createInvoice(Invoice input) {
        if (input == null) {
            throw new IllegalArgumentException("Invoice details are missing.");
        }
        if (input.getPatient() == null || input.getPatient().getId() == null) {
            throw new IllegalArgumentException("Please select a patient for the invoice.");
        }
        input.setConsultationFee(nonNegative(input.getConsultationFee(), "Consultation fee"));
        input.setMedicineCharges(nonNegative(input.getMedicineCharges(), "Medicine charges"));
        input.setOtherCharges(nonNegative(input.getOtherCharges(), "Other charges"));
        input.setDiscount(nonNegative(input.getDiscount(), "Discount"));
        if (input.getIssueDate() == null) {
            input.setIssueDate(LocalDate.now());
        }
        if (input.getDueDate() != null && input.getDueDate().isBefore(input.getIssueDate())) {
            throw new IllegalArgumentException("Due date cannot be before the issue date.");
        }
        input.setId(null);
        input.setInvoiceNumber(null);
        input.setPaidAmount(BigDecimal.ZERO);
        input.setStatus(Invoice.UNPAID);
        input.recalculateTotal();
        if (input.getTotalAmount().signum() <= 0) {
            throw new IllegalArgumentException("Invoice total must be greater than zero.");
        }
        input.setNotes(clean(input.getNotes()));
        return invoiceDAO.save(input);
    }

    public Invoice cancelInvoice(Long id) {
        Invoice invoice = getInvoice(id);
        if (invoice.isCancelled()) {
            throw new IllegalStateException("This invoice is already cancelled.");
        }
        if (invoiceDAO.hasPayments(id)) {
            throw new IllegalStateException("This invoice already has payments recorded. "
                    + "Delete the payments first if you really need to cancel it.");
        }
        invoice.setStatus(Invoice.CANCELLED);
        return invoiceDAO.update(invoice);
    }

    public void deleteInvoice(Long id) {
        Invoice invoice = getInvoice(id);
        if (invoiceDAO.hasPayments(id)) {
            throw new IllegalStateException("Invoice " + invoice.getInvoiceNumber()
                    + " has payments recorded. Delete those payments before deleting the invoice.");
        }
        invoiceDAO.delete(id);
    }

    /* ------------------------- Payments ------------------------- */

    public List<Payment> getAllPayments() {
        return paymentDAO.findAll();
    }

    public List<Payment> searchPayments(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return paymentDAO.findAll();
        }
        return paymentDAO.search(keyword.trim());
    }

    public List<Payment> getPaymentsByInvoice(Long invoiceId) {
        return paymentDAO.findByInvoice(invoiceId);
    }

    public BigDecimal getTotalCollected() {
        return paymentDAO.totalCollected();
    }

    public Payment recordPayment(Long invoiceId, BigDecimal amount, String method,
                                 String transactionReference, String notes, String receivedBy) {
        if (invoiceId == null) {
            throw new IllegalArgumentException("Please select an invoice to pay.");
        }
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than zero.");
        }
        if (amount.scale() > 2) {
            throw new IllegalArgumentException("Payment amount can have at most 2 decimal places.");
        }
        if (method == null || method.isBlank()) {
            method = "CASH";
        }
        List<String> allowedMethods = List.of("CASH", "CARD", "UPI", "NET_BANKING", "INSURANCE");
        if (!allowedMethods.contains(method)) {
            throw new IllegalArgumentException("Please choose a valid payment method.");
        }
        Invoice invoice = getInvoice(invoiceId);
        Payment payment = new Payment();
        payment.setInvoice(invoice);
        payment.setAmount(amount);
        payment.setPaymentMethod(method);
        payment.setTransactionReference(clean(transactionReference));
        payment.setNotes(clean(notes));
        payment.setReceivedBy(clean(receivedBy));
        payment.setPaymentDate(LocalDateTime.now());
        return paymentDAO.save(payment);
    }

    public void deletePayment(Long paymentId) {
        if (paymentId == null || paymentDAO.findById(paymentId) == null) {
            throw new IllegalArgumentException("Payment not found.");
        }
        paymentDAO.delete(paymentId);
    }

    private BigDecimal nonNegative(BigDecimal value, String label) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        if (value.signum() < 0) {
            throw new IllegalArgumentException(label + " cannot be negative.");
        }
        return value;
    }

    private String clean(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
