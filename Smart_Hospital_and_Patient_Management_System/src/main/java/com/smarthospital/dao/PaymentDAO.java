package com.smarthospital.dao;

import com.smarthospital.entity.Payment;

import java.math.BigDecimal;
import java.util.List;

public interface PaymentDAO {

    /**
     * Saves the payment and updates the invoice paid amount/status in the same transaction.
     */
    Payment save(Payment payment);

    Payment findById(Long id);

    /** Deletes the payment and reverses it on the invoice in the same transaction. */
    void delete(Long id);

    List<Payment> findAll();

    List<Payment> findByInvoice(Long invoiceId);

    List<Payment> search(String keyword);

    long count();

    /** Aggregate: SUM of all payments. */
    BigDecimal totalCollected();
}
