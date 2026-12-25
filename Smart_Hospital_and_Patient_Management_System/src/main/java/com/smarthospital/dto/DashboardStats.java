package com.smarthospital.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Values shown on the dashboard and used for the charts.
 */
public class DashboardStats {

    private long totalPatients;
    private long totalDoctors;
    private long totalDepartments;
    private long totalAppointments;
    private long todayAppointments;
    private long upcomingAppointments;
    private long scheduledAppointments;
    private long completedAppointments;
    private long cancelledAppointments;
    private long totalPrescriptions;
    private long totalInvoices;
    private long unpaidInvoices;

    private BigDecimal totalRevenue = BigDecimal.ZERO;   // money collected
    private BigDecimal pendingRevenue = BigDecimal.ZERO; // balance still to collect
    private BigDecimal totalBilled = BigDecimal.ZERO;    // invoiced (excluding cancelled)

    private List<String> monthLabels = new ArrayList<>();
    private List<Long> monthAppointments = new ArrayList<>();
    private List<BigDecimal> monthRevenue = new ArrayList<>();

    /** Result of the first-level cache demonstration query. */
    private String firstLevelCacheResult = "";

    public long getTotalPatients() {
        return totalPatients;
    }

    public void setTotalPatients(long totalPatients) {
        this.totalPatients = totalPatients;
    }

    public long getTotalDoctors() {
        return totalDoctors;
    }

    public void setTotalDoctors(long totalDoctors) {
        this.totalDoctors = totalDoctors;
    }

    public long getTotalDepartments() {
        return totalDepartments;
    }

    public void setTotalDepartments(long totalDepartments) {
        this.totalDepartments = totalDepartments;
    }

    public long getTotalAppointments() {
        return totalAppointments;
    }

    public void setTotalAppointments(long totalAppointments) {
        this.totalAppointments = totalAppointments;
    }

    public long getTodayAppointments() {
        return todayAppointments;
    }

    public void setTodayAppointments(long todayAppointments) {
        this.todayAppointments = todayAppointments;
    }

    public long getUpcomingAppointments() {
        return upcomingAppointments;
    }

    public void setUpcomingAppointments(long upcomingAppointments) {
        this.upcomingAppointments = upcomingAppointments;
    }

    public long getScheduledAppointments() {
        return scheduledAppointments;
    }

    public void setScheduledAppointments(long scheduledAppointments) {
        this.scheduledAppointments = scheduledAppointments;
    }

    public long getCompletedAppointments() {
        return completedAppointments;
    }

    public void setCompletedAppointments(long completedAppointments) {
        this.completedAppointments = completedAppointments;
    }

    public long getCancelledAppointments() {
        return cancelledAppointments;
    }

    public void setCancelledAppointments(long cancelledAppointments) {
        this.cancelledAppointments = cancelledAppointments;
    }

    public long getTotalPrescriptions() {
        return totalPrescriptions;
    }

    public void setTotalPrescriptions(long totalPrescriptions) {
        this.totalPrescriptions = totalPrescriptions;
    }

    public long getTotalInvoices() {
        return totalInvoices;
    }

    public void setTotalInvoices(long totalInvoices) {
        this.totalInvoices = totalInvoices;
    }

    public long getUnpaidInvoices() {
        return unpaidInvoices;
    }

    public void setUnpaidInvoices(long unpaidInvoices) {
        this.unpaidInvoices = unpaidInvoices;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    public BigDecimal getPendingRevenue() {
        return pendingRevenue;
    }

    public void setPendingRevenue(BigDecimal pendingRevenue) {
        this.pendingRevenue = pendingRevenue;
    }

    public BigDecimal getTotalBilled() {
        return totalBilled;
    }

    public void setTotalBilled(BigDecimal totalBilled) {
        this.totalBilled = totalBilled;
    }

    public List<String> getMonthLabels() {
        return monthLabels;
    }

    public void setMonthLabels(List<String> monthLabels) {
        this.monthLabels = monthLabels;
    }

    public List<Long> getMonthAppointments() {
        return monthAppointments;
    }

    public void setMonthAppointments(List<Long> monthAppointments) {
        this.monthAppointments = monthAppointments;
    }

    public List<BigDecimal> getMonthRevenue() {
        return monthRevenue;
    }

    public void setMonthRevenue(List<BigDecimal> monthRevenue) {
        this.monthRevenue = monthRevenue;
    }

    public String getFirstLevelCacheResult() {
        return firstLevelCacheResult;
    }

    public void setFirstLevelCacheResult(String firstLevelCacheResult) {
        this.firstLevelCacheResult = firstLevelCacheResult;
    }
}
