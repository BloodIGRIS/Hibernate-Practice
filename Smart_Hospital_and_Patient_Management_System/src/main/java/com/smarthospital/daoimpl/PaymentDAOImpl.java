package com.smarthospital.daoimpl;

import com.smarthospital.dao.PaymentDAO;
import com.smarthospital.entity.Invoice;
import com.smarthospital.entity.Payment;
import com.smarthospital.utility.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.math.BigDecimal;
import java.util.List;

public class PaymentDAOImpl implements PaymentDAO {

    private static final String BASE_QUERY =
            "select p from Payment p join fetch p.invoice i join fetch i.patient";

    @Override
    public Payment save(Payment payment) {
        Transaction tx = null;
        Session session = HibernateUtil.openSession();
        try {
            tx = session.beginTransaction();
            if (payment.getInvoice() == null || payment.getInvoice().getId() == null) {
                throw new IllegalArgumentException("Please select an invoice for the payment");
            }
            Invoice invoice = session.get(Invoice.class, payment.getInvoice().getId());
            if (invoice == null) {
                throw new IllegalArgumentException("Selected invoice does not exist");
            }
            if (Invoice.CANCELLED.equalsIgnoreCase(invoice.getStatus())) {
                throw new IllegalStateException("Payments cannot be recorded on a cancelled invoice");
            }
            BigDecimal amount = payment.getAmount();
            if (amount == null || amount.signum() <= 0) {
                throw new IllegalArgumentException("Payment amount must be greater than zero");
            }
            amount = amount.setScale(2, java.math.RoundingMode.UNNECESSARY);
            payment.setAmount(amount);
            BigDecimal balance = invoice.getBalance();
            if (amount.compareTo(balance) > 0) {
                throw new IllegalArgumentException(
                        "Payment amount cannot exceed the outstanding balance of " + balance);
            }
            payment.setInvoice(invoice);
            BigDecimal paid = (invoice.getPaidAmount() == null ? BigDecimal.ZERO : invoice.getPaidAmount())
                    .add(amount);
            invoice.setPaidAmount(paid);
            invoice.refreshStatus();
            session.persist(payment);
            tx.commit();
            return payment;
        } catch (RuntimeException ex) {
            rollback(tx);
            throw ex;
        } finally {
            session.close();
        }
    }

    @Override
    public Payment findById(Long id) {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery(BASE_QUERY + " where p.id = :id", Payment.class)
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
            Payment payment = session.get(Payment.class, id);
            if (payment != null) {
                Invoice invoice = session.get(Invoice.class, payment.getInvoice().getId());
                if (invoice != null && !Invoice.CANCELLED.equalsIgnoreCase(invoice.getStatus())) {
                    BigDecimal paid = (invoice.getPaidAmount() == null ? BigDecimal.ZERO : invoice.getPaidAmount())
                            .subtract(payment.getAmount());
                    if (paid.signum() < 0) {
                        paid = BigDecimal.ZERO;
                    }
                    invoice.setPaidAmount(paid);
                    invoice.refreshStatus();
                }
                session.remove(payment);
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
    public List<Payment> findAll() {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery(BASE_QUERY + " order by p.paymentDate desc, p.id desc", Payment.class).list();
        }
    }

    @Override
    public List<Payment> findByInvoice(Long invoiceId) {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery(
                            BASE_QUERY + " where p.invoice.id = :id order by p.paymentDate desc, p.id desc",
                            Payment.class)
                    .setParameter("id", invoiceId)
                    .list();
        }
    }

    @Override
    public List<Payment> search(String keyword) {
        try (Session session = HibernateUtil.openSession()) {
            String hql = BASE_QUERY
                    + " where lower(i.invoiceNumber) like :kw"
                    + " or lower(concat(i.patient.firstName, ' ', i.patient.lastName)) like :kw"
                    + " or lower(coalesce(p.transactionReference, '')) like :kw"
                    + " or lower(p.paymentMethod) like :kw"
                    + " order by p.paymentDate desc, p.id desc";
            return session.createQuery(hql, Payment.class)
                    .setParameter("kw", "%" + keyword.toLowerCase() + "%")
                    .list();
        }
    }

    @Override
    public long count() {
        try (Session session = HibernateUtil.openSession()) {
            return session.createQuery("select count(p) from Payment p", Long.class).uniqueResult();
        }
    }

    @Override
    public BigDecimal totalCollected() {
        try (Session session = HibernateUtil.openSession()) {
            BigDecimal total = session.createQuery(
                            "select coalesce(sum(p.amount), 0) from Payment p", BigDecimal.class)
                    .uniqueResult();
            return total == null ? BigDecimal.ZERO : total;
        }
    }

    private void rollback(Transaction tx) {
        if (tx != null && tx.isActive()) {
            tx.rollback();
        }
    }
}
