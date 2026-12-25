package com.smarthospital.service;

import com.smarthospital.dao.DashboardDAO;
import com.smarthospital.daoimpl.DashboardDAOImpl;
import com.smarthospital.dto.DashboardStats;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Dashboard counters and report aggregates.
 */
public class DashboardService {

    private final DashboardDAO dashboardDAO = new DashboardDAOImpl();

    public DashboardStats getDashboardStats() {
        return dashboardDAO.loadStats();
    }

    public Map<String, Long> getAppointmentCountByStatus() {
        return dashboardDAO.appointmentCountByStatus();
    }

    public Map<String, Long> getAppointmentCountByDepartment() {
        return dashboardDAO.appointmentCountByDepartment();
    }

    public Map<String, Long> getAppointmentCountByDoctor(LocalDate from, LocalDate to) {
        return dashboardDAO.appointmentCountByDoctor(from, to);
    }

    public Map<String, Long> getAppointmentCountByStatus(LocalDate from, LocalDate to) {
        return dashboardDAO.appointmentCountByStatus(from, to);
    }

    public BigDecimal getBilledBetween(LocalDate from, LocalDate to) {
        return dashboardDAO.billedBetween(from, to);
    }

    public BigDecimal getCollectedBetween(LocalDate from, LocalDate to) {
        return dashboardDAO.collectedBetween(from.atStartOfDay(), to.atTime(23, 59, 59));
    }

    public String verifyFirstLevelCache() {
        return dashboardDAO.verifyFirstLevelCache();
    }
}
