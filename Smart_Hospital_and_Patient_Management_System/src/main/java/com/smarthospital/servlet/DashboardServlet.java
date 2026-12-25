package com.smarthospital.servlet;

import com.smarthospital.service.AppointmentService;
import com.smarthospital.service.BillingService;
import com.smarthospital.service.DashboardService;
import com.smarthospital.dto.DashboardStats;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final DashboardService dashboardService = new DashboardService();
    private final AppointmentService appointmentService = new AppointmentService();
    private final BillingService billingService = new BillingService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            DashboardStats stats = dashboardService.getDashboardStats();
            request.setAttribute("stats", stats);
            request.setAttribute("statusCounts", dashboardService.getAppointmentCountByStatus());
            request.setAttribute("upcomingAppointments", appointmentService.getUpcomingAppointments(6));
            request.setAttribute("recentInvoices", billingService.getRecentInvoices(5));
            request.getRequestDispatcher("/views/dashboard.jsp").forward(request, response);
        } catch (RuntimeException ex) {
            request.setAttribute("error", "Could not load the dashboard: " + ex.getMessage());
            request.setAttribute("stats", new DashboardStats());
            request.getRequestDispatcher("/views/dashboard.jsp").forward(request, response);
        }
    }
}
