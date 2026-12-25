package com.smarthospital.dao;

import com.smarthospital.dto.DashboardStats;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Read-only aggregate (HQL) queries used by the dashboard and reports.
 */
public interface DashboardDAO {

    /** Dashboard counters, 6-month trend and first-level cache check. */
    DashboardStats loadStats();

    /** [status, count] grouped by appointment status. */
    Map<String, Long> appointmentCountByStatus();

    /** [department name, count] grouped by department. */
    Map<String, Long> appointmentCountByDepartment();

    /** [doctor name, count] for appointments between two dates. */
    Map<String, Long> appointmentCountByDoctor(LocalDate from, LocalDate to);

    /** [status, count] for appointments between two dates. */
    Map<String, Long> appointmentCountByStatus(LocalDate from, LocalDate to);

    /** SUM(invoice total) for invoices issued between two dates (excluding cancelled). */
    BigDecimal billedBetween(LocalDate from, LocalDate to);

    /** SUM(payment amount) for payments received between two timestamps. */
    BigDecimal collectedBetween(LocalDateTime from, LocalDateTime to);

    /**
     * Loads the same entity twice in one Session to demonstrate Hibernate's first-level cache.
     */
    String verifyFirstLevelCache();
}
