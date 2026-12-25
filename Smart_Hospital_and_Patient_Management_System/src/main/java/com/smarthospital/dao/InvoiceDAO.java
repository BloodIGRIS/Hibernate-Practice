package com.smarthospital.dao;

import com.smarthospital.entity.Invoice;

import java.util.List;

public interface InvoiceDAO {

    /** Saves the invoice and generates its invoice number from the generated id. */
    Invoice save(Invoice invoice);

    Invoice update(Invoice invoice);

    Invoice findById(Long id);

    void delete(Long id);

    List<Invoice> findAll();

    /** HQL search by invoice number / patient name keyword and status. */
    List<Invoice> search(String keyword, String status);

    List<Invoice> findByPatient(Long patientId);

    List<Invoice> findRecent(int limit);

    long count();

    boolean hasPayments(Long invoiceId);
}
