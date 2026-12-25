package com.smarthospital.servlet;

import com.smarthospital.service.DashboardService;
import com.smarthospital.utility.WebUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;

@WebServlet("/reports")
public class ReportServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final DashboardService dashboardService = new DashboardService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        LocalDate today = LocalDate.now();
        LocalDate from = parseDate(WebUtil.param(request, "from"), today.withDayOfMonth(1));
        LocalDate to = parseDate(WebUtil.param(request, "to"), today);
        if (from.isAfter(to)) {
            LocalDate swap = from;
            from = to;
            to = swap;
        }
        try {
            Map<String, Long> statusCounts = dashboardService.getAppointmentCountByStatus(from, to);
            long total = 0;
            for (Long value : statusCounts.values()) {
                total += value;
            }
            request.setAttribute("fromDate", from.toString());
            request.setAttribute("toDate", to.toString());
            request.setAttribute("statusCounts", statusCounts);
            request.setAttribute("doctorCounts", dashboardService.getAppointmentCountByDoctor(from, to));
            request.setAttribute("departmentCounts", dashboardService.getAppointmentCountByDepartment());
            request.setAttribute("totalAppointments", total);
            request.setAttribute("completedCount", statusCounts.getOrDefault("COMPLETED", 0L));
            request.setAttribute("cancelledCount", statusCounts.getOrDefault("CANCELLED", 0L));
            request.setAttribute("scheduledCount", statusCounts.getOrDefault("SCHEDULED", 0L));
            request.setAttribute("billedAmount", dashboardService.getBilledBetween(from, to));
            request.setAttribute("collectedAmount", dashboardService.getCollectedBetween(from, to));
            request.setAttribute("cacheResult", dashboardService.verifyFirstLevelCache());
            request.getRequestDispatcher("/views/reports.jsp").forward(request, response);
        } catch (RuntimeException ex) {
            WebUtil.flashError(request, "Could not build the report: " + ex.getMessage());
            response.sendRedirect(request.getContextPath() + "/reports");
        }
    }

    private LocalDate parseDate(String value, LocalDate fallback) {
        if (value == null || value.isEmpty()) {
            return fallback;
        }
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException ex) {
            return fallback;
        }
    }
}
