package com.smarthospital.daoimpl;

import com.smarthospital.dao.InvoiceDAO;
import com.smarthospital.entity.Invoice;
import com.smarthospital.entity.Patient;
import com.smarthospital.utility.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class InvoiceDAOImpl implements InvoiceDAO {

    private static final String BASE_QUERY = "select i from Invoice i join fetch i.patient";

    @Override
    public Invoice save(Invoice invoice) {
        Transaction tx = null;
        Session session = HibernateUtil.openSession();
        try {
            tx = session.beginTransaction();
            if (invoice.getPatient() != null && invoice.getPatient().getId() != null) {
                Patient managed = session.get(Patient.class, invoice.getPatient().getId());
                if (managed == null) {
                    throw new IllegalArgumentException("Selected patient does not exist");
                }
                invoice.setPatient(managed);
            }
            if (invoice.getIssueDate() == null) {
                invoice.setIssueDate(LocalDate.now());
            }
            if (invoice.getInvoiceNumber() == null || invoice.getInvoiceNumber().isBlank()) {
                long next = nextInvoiceSequence(session);
                invoice.setInvoiceNumber(String.format("INV-%d-%04d", invoice.getIssueDate().getYear(), next));
            }
            if (invoice.getPaidAmount() == null) {
                invoice.setPaidAmount(BigDecimal.ZERO);
            }
            invoice.setStatus(Invoice.UNPAID);
            invoice.recalculateTotal();
            invoice.refreshStatus();
            session.persist(invoice);
            tx.commit();
            return invoice;
        } catch (RuntimeException ex) {
            rollback(tx);
            throw ex;
        } finally {
            session.close();
        }
    }

    @Override
    public Invoice update(Invoice invoice) {
        Transaction tx = null;
        Session session = HibernateUtil.openSession();
        try {
            tx = session.beginTransaction();
            Invoice managed = session.get(Invoice.class, invoice.getId());
            if (managed == null) {
                throw new IllegalArgumentException("Invoice not found");
            }
            if (invoice.getPatient() != null && invoice.getPatient().getId() != null) {
                managed.setPatient(session.get(Patient.class, invoice.getPatient().getId()));
            }
            managed.setIssueDate(invoice.getIssueDate());
            managed.setDueDate(invoice.getDueDate());
            managed.setConsultationFee(invoice.getConsultationFee());
            managed.setMedicineCharges(invoice.getMedicineCharges());
            managed.setOtherCharges(invoice.getOtherCharges());
            managed.setDiscount(invoice.getDiscount());
            managed.setNotes(invoice.getNotes());
            if (invoice.getStatus() != null) {
                managed.setStatus(invoice.getStatus());
            }
            if (managed.getPaidAmount() == null) {
                managed.setPaidAmount(BigDecimal.ZERO);
            }
            managed.recalculateTotal();
            managed.refreshStatus();
            tx.commit();
            return managed;
        } catch (RuntimeException ex) {
            rollback(tx);
            throw ex;
        } finally {
            session.close();
        }
    }

    @Override
    public Invoice findById(Long id) {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery(BASE_QUERY + " where i.id = :id", Invoice.class)
                    .setParameter("id", id)
                    .uniqueResult();
        }
    }

    @Override
    public void delete(Long id) {
        Transaction tx = null;
        Session session = HibernateUtil.openSession();
        try {
            tx = session.beginTransaction();
            Invoice invoice = session.get(Invoice.class, id);
            if (invoice != null) {
                session.remove(invoice);
            }
            tx.commit();
        } catch (RuntimeException ex) {
            rollback(tx);
            throw ex;
        } finally {
            session.close();
        }
    }

    @Override
    public List<Invoice> findAll() {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery(BASE_QUERY + " order by i.issueDate desc, i.id desc", Invoice.class).list();
        }
    }

    @Override
    public List<Invoice> search(String keyword, String status) {
        try (Session session = HibernateUtil.openSession()) {
            StringBuilder hql = new StringBuilder(BASE_QUERY + " where 1 = 1");
            boolean hasKeyword = keyword != null && !keyword.isBlank();
            boolean hasStatus = status != null && !status.isBlank();
            if (hasKeyword) {
                hql.append(" and (lower(i.invoiceNumber) like :kw")
                        .append(" or lower(concat(i.patient.firstName, ' ', i.patient.lastName)) like :kw")
                        .append(" or i.patient.phone like :kw)");
            }
            if (hasStatus) {
                hql.append(" and i.status = :status");
            }
            hql.append(" order by i.issueDate desc, i.id desc");
            var query = session.createQuery(hql.toString(), Invoice.class);
            if (hasKeyword) {
                query.setParameter("kw", "%" + keyword.toLowerCase() + "%");
            }
            if (hasStatus) {
                query.setParameter("status", status);
            }
            return query.list();
        }
    }

    @Override
    public List<Invoice> findByPatient(Long patientId) {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery(
                            BASE_QUERY + " where i.patient.id = :pid order by i.issueDate desc, i.id desc",
                            Invoice.class)
                    .setParameter("pid", patientId)
                    .list();
        }
    }

    @Override
    public List<Invoice> findRecent(int limit) {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery(BASE_QUERY + " order by i.issueDate desc, i.id desc", Invoice.class)
                    .setMaxResults(limit)
                    .list();
        }
    }

    @Override
    public long count() {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery("select count(i) from Invoice i", Long.class).uniqueResult();
        }
    }

    public long nextInvoiceSequence() {
        try (Session session = HibernateUtil.openSession()) {
            return nextInvoiceSequence(session);
        }
    }

    private long nextInvoiceSequence(Session session) {
        Long maxId = session.createQuery("select coalesce(max(i.id), 0) from Invoice i", Long.class).uniqueResult();
        return (maxId == null ? 0 : maxId) + 1;
    }

    @Override
    public boolean hasPayments(Long invoiceId) {
        try (Session session = HibernateUtil.openSession()) {
            long count = session.createQuery(
                            "select count(p) from Payment p where p.invoice.id = :id", Long.class)
                    .setParameter("id", invoiceId)
                    .uniqueResult();
            return count > 0;
        }
    }

    private void rollback(Transaction tx) {
        if (tx != null && tx.isActive()) {
            tx.rollback();
        }
    }
}
