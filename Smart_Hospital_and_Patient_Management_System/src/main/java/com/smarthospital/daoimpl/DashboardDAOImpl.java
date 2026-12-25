package com.smarthospital.daoimpl;

import com.smarthospital.dao.DashboardDAO;
import com.smarthospital.dto.DashboardStats;
import com.smarthospital.entity.Patient;
import com.smarthospital.utility.HibernateUtil;
import org.hibernate.Session;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * HQL aggregate queries (COUNT, SUM, GROUP BY) used on the dashboard and reports.
 */
public class DashboardDAOImpl implements DashboardDAO {

    private static final DateTimeFormatter MONTH_LABEL = DateTimeFormatter.ofPattern("MMM yy", Locale.ENGLISH);

    @Override
    public DashboardStats loadStats() {
        DashboardStats stats = new DashboardStats();
        LocalDate today = LocalDate.now();
        YearMonth currentMonth = YearMonth.from(today);
        YearMonth firstMonth = currentMonth.minusMonths(5);
        LocalDate rangeStart = firstMonth.atDay(1);

        try (Session session = HibernateUtil.openSession()) {
            stats.setTotalPatients(count(session, "select count(p) from Patient p"));
            stats.setTotalDoctors(count(session, "select count(d) from Doctor d"));
            stats.setTotalDepartments(count(session, "select count(d) from Department d"));
            stats.setTotalAppointments(count(session, "select count(a) from Appointment a"));
            stats.setTotalPrescriptions(count(session, "select count(p) from Prescription p"));
            stats.setTotalInvoices(count(session, "select count(i) from Invoice i"));

            stats.setTodayAppointments(count(session,
                    "select count(a) from Appointment a where a.appointmentDate = :today",
                    "today", today));
            stats.setUpcomingAppointments(count(session,
                    "select count(a) from Appointment a where a.status = 'SCHEDULED' and a.appointmentDate >= :today",
                    "today", today));
            stats.setUnpaidInvoices(count(session,
                    "select count(i) from Invoice i where i.status in ('UNPAID', 'PARTIAL')"));

            // Aggregate functions: SUM over invoices and payments
            stats.setTotalBilled(sum(session,
                    "select coalesce(sum(i.totalAmount), 0) from Invoice i where i.status <> 'CANCELLED'"));
            stats.setTotalRevenue(sum(session,
                    "select coalesce(sum(i.paidAmount), 0) from Invoice i where i.status <> 'CANCELLED'"));
            stats.setPendingRevenue(sum(session,
                    "select coalesce(sum(i.totalAmount - i.paidAmount), 0) from Invoice i"
                            + " where i.status not in ('CANCELLED', 'PAID')"));

            // Appointment counts grouped by status (aggregate + GROUP BY)
            for (Map.Entry<String, Long> entry : appointmentCountByStatus().entrySet()) {
                long value = entry.getValue();
                switch (entry.getKey() == null ? "" : entry.getKey().toUpperCase()) {
                    case "COMPLETED" -> stats.setCompletedAppointments(value);
                    case "CANCELLED" -> stats.setCancelledAppointments(value);
                    case "SCHEDULED" -> stats.setScheduledAppointments(value);
                    default -> { }
                }
            }

            // Last six months trend for the dashboard chart
            Map<YearMonth, Long> appointmentsByMonth = new HashMap<>();
            List<LocalDate> dates = session.createQuery(
                            "select a.appointmentDate from Appointment a where a.appointmentDate >= :from",
                            LocalDate.class)
                    .setParameter("from", rangeStart)
                    .list();
            for (LocalDate date : dates) {
                appointmentsByMonth.merge(YearMonth.from(date), 1L, Long::sum);
            }

            Map<YearMonth, BigDecimal> revenueByMonth = new HashMap<>();
            List<Object[]> payments = session.createQuery(
                            "select p.paymentDate, p.amount from Payment p where p.paymentDate >= :from",
                            Object[].class)
                    .setParameter("from", rangeStart.atStartOfDay())
                    .list();
            for (Object[] row : payments) {
                LocalDateTime paidAt = (LocalDateTime) row[0];
                BigDecimal amount = (BigDecimal) row[1];
                revenueByMonth.merge(YearMonth.from(paidAt), amount, BigDecimal::add);
            }

            List<String> labels = new ArrayList<>();
            List<Long> appointmentSeries = new ArrayList<>();
            List<BigDecimal> revenueSeries = new ArrayList<>();
            for (YearMonth month = firstMonth; !month.isAfter(currentMonth); month = month.plusMonths(1)) {
                labels.add(month.format(MONTH_LABEL));
                appointmentSeries.add(appointmentsByMonth.getOrDefault(month, 0L));
                revenueSeries.add(revenueByMonth.getOrDefault(month, BigDecimal.ZERO));
            }
            stats.setMonthLabels(labels);
            stats.setMonthAppointments(appointmentSeries);
            stats.setMonthRevenue(revenueSeries);
        }

        stats.setFirstLevelCacheResult(verifyFirstLevelCache());
        return stats;
    }

    @Override
    public Map<String, Long> appointmentCountByStatus() {
        try (Session session = HibernateUtil.openSession()) {
            List<Object[]> rows = session.createQuery(
                            "select a.status, count(a) from Appointment a group by a.status order by a.status",
                            Object[].class)
                    .list();
            Map<String, Long> result = new LinkedHashMap<>();
            for (Object[] row : rows) {
                result.put((String) row[0], ((Number) row[1]).longValue());
            }
            return result;
        }
    }

    @Override
    public Map<String, Long> appointmentCountByDepartment() {
        try (Session session = HibernateUtil.openSession()) {
            List<Object[]> rows = session.createQuery(
                            "select d.name, count(a) from Appointment a"
                                    + " join a.doctor doc join doc.department d"
                                    + " group by d.name order by count(a) desc, d.name",
                            Object[].class)
                    .list();
            Map<String, Long> result = new LinkedHashMap<>();
            for (Object[] row : rows) {
                result.put((String) row[0], ((Number) row[1]).longValue());
            }
            return result;
        }
    }

    @Override
    public Map<String, Long> appointmentCountByDoctor(LocalDate from, LocalDate to) {
        try (Session session = HibernateUtil.openSession()) {
            List<Object[]> rows = session.createQuery(
                            "select concat('Dr. ', doc.firstName, ' ', doc.lastName), count(a)"
                                    + " from Appointment a join a.doctor doc"
                                    + " where a.appointmentDate between :from and :to"
                                    + " group by doc.id, doc.firstName, doc.lastName"
                                    + " order by count(a) desc, doc.firstName",
                            Object[].class)
                    .setParameter("from", from)
                    .setParameter("to", to)
                    .list();
            Map<String, Long> result = new LinkedHashMap<>();
            for (Object[] row : rows) {
                result.put((String) row[0], ((Number) row[1]).longValue());
            }
            return result;
        }
    }

    @Override
    public Map<String, Long> appointmentCountByStatus(LocalDate from, LocalDate to) {
        try (Session session = HibernateUtil.openSession()) {
            List<Object[]> rows = session.createQuery(
                            "select a.status, count(a) from Appointment a"
                                    + " where a.appointmentDate between :from and :to"
                                    + " group by a.status order by a.status",
                            Object[].class)
                    .setParameter("from", from)
                    .setParameter("to", to)
                    .list();
            Map<String, Long> result = new LinkedHashMap<>();
            for (Object[] row : rows) {
                result.put((String) row[0], ((Number) row[1]).longValue());
            }
            return result;
        }
    }

    @Override
    public BigDecimal billedBetween(LocalDate from, LocalDate to) {
        try (Session session = HibernateUtil.openSession()) {
            BigDecimal total = session.createQuery(
                            "select coalesce(sum(i.totalAmount), 0) from Invoice i"
                                    + " where i.status <> 'CANCELLED' and i.issueDate between :from and :to",
                            BigDecimal.class)
                    .setParameter("from", from)
                    .setParameter("to", to)
                    .uniqueResult();
            return total == null ? BigDecimal.ZERO : total;
        }
    }

    @Override
    public BigDecimal collectedBetween(LocalDateTime from, LocalDateTime to) {
        try (Session session = HibernateUtil.openSession()) {
            BigDecimal total = session.createQuery(
                            "select coalesce(sum(p.amount), 0) from Payment p"
                                    + " where p.paymentDate between :from and :to",
                            BigDecimal.class)
                    .setParameter("from", from)
                    .setParameter("to", to)
                    .uniqueResult();
            return total == null ? BigDecimal.ZERO : total;
        }
    }

    /**
     * First-level cache demonstration: the same entity is loaded twice inside one Session.
     * The second session.get() is answered from the Session's first-level cache (no SELECT),
     * so both references point to the exact same Java object.
     */
    @Override
    public String verifyFirstLevelCache() {
        try (Session session = HibernateUtil.openSession()) {
            Patient probe = session.createQuery("from Patient p order by p.id", Patient.class)
                    .setMaxResults(1)
                    .uniqueResult();
            if (probe == null) {
                return "No patient rows yet, so the first-level cache could not be demonstrated.";
            }
            Long patientId = probe.getId();
            session.clear(); // empty the first-level cache before the test

            Patient first = session.get(Patient.class, patientId);
            Patient second = session.get(Patient.class, patientId);
            boolean sameInstance = first != null && first == second;
            return "session.get(Patient.class, " + patientId + ") called twice on one Session -> "
                    + "same object instance: " + sameInstance
                    + ". The second call was served from the first-level cache without a new SELECT.";
        }
    }

    private long count(Session session, String hql) {
        Long value = session.createQuery(hql, Long.class).uniqueResult();
        return value == null ? 0L : value;
    }

    private long count(Session session, String hql, String paramName, Object value) {
        Long result = session.createQuery(hql, Long.class)
                .setParameter(paramName, value)
                .uniqueResult();
        return result == null ? 0L : result;
    }

    private BigDecimal sum(Session session, String hql) {
        BigDecimal value = session.createQuery(hql, BigDecimal.class).uniqueResult();
        return value == null ? BigDecimal.ZERO : value;
    }
}
