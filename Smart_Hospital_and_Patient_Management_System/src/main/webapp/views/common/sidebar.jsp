<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<aside class="sidebar" id="sidebar" aria-label="Main navigation">
    <div class="brand">
        <span class="brand-mark" aria-hidden="true">
            <svg viewBox="0 0 24 24" width="22" height="22" fill="none">
                <path d="M18.72 7.30A8.2 8.2 0 1 0 18.72 16.70" stroke="#14513F" stroke-width="2.3" stroke-linecap="round"/>
                <path d="M8.4 12.2l2.5 2.4 4.7-4.8" stroke="#C63D2B" stroke-width="2.3" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
        </span>
        <span class="brand-text">
            <strong>OneVistaCare</strong>
            <small>OVC &middot; Staff workspace</small>
        </span>
    </div>

    <nav class="nav">
        <p class="nav-label">Overview</p>
        <a class="nav-link ${activeMenu == 'dashboard' ? 'active' : ''}" href="${ctx}/dashboard">
            <svg viewBox="0 0 24 24" aria-hidden="true"><rect x="3" y="3" width="7" height="7" rx="1.5"/><rect x="14" y="3" width="7" height="7" rx="1.5"/><rect x="3" y="14" width="7" height="7" rx="1.5"/><rect x="14" y="14" width="7" height="7" rx="1.5"/></svg>
            <span>Dashboard</span>
        </a>

        <p class="nav-label">Patient care</p>
        <a class="nav-link ${activeMenu == 'patients' ? 'active' : ''}" href="${ctx}/patients">
            <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M22 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></svg>
            <span>Patients</span>
        </a>
        <a class="nav-link ${activeMenu == 'doctors' ? 'active' : ''}" href="${ctx}/doctors">
            <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M4.8 2.3A.3.3 0 1 0 5 2H4a2 2 0 0 0-2 2v5a6 6 0 0 0 6 6 6 6 0 0 0 6-6V4a2 2 0 0 0-2-2h-1a.2.2 0 1 0 .3.3"/><path d="M8 15v1a6 6 0 0 0 6 6 6 6 0 0 0 6-6v-4"/><circle cx="20" cy="10" r="2"/></svg>
            <span>Doctors</span>
        </a>
        <a class="nav-link ${activeMenu == 'appointments' ? 'active' : ''}" href="${ctx}/appointments">
            <svg viewBox="0 0 24 24" aria-hidden="true"><rect x="3" y="4" width="18" height="18" rx="2"/><path d="M16 2v4M8 2v4M3 10h18"/></svg>
            <span>Appointments</span>
        </a>
        <a class="nav-link ${activeMenu == 'prescriptions' ? 'active' : ''}" href="${ctx}/prescriptions">
            <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><path d="M14 2v6h6"/><path d="M8 13h8M8 17h5"/></svg>
            <span>Prescriptions</span>
        </a>
        <a class="nav-link ${activeMenu == 'medical-records' ? 'active' : ''}" href="${ctx}/medical-records">
            <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20"/><path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z"/><path d="M9 7h6M9 11h6"/></svg>
            <span>Medical records</span>
        </a>

        <p class="nav-label">Billing</p>
        <a class="nav-link ${activeMenu == 'invoices' ? 'active' : ''}" href="${ctx}/invoices">
            <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M4 2v20l2-1 2 1 2-1 2 1 2-1 2 1 2-1 2 1V2l-2 1-2-1-2 1-2-1-2 1-2-1-2 1z"/><path d="M8 7h8M8 11h8M8 15h5"/></svg>
            <span>Invoices</span>
        </a>
        <a class="nav-link ${activeMenu == 'payments' ? 'active' : ''}" href="${ctx}/payments">
            <svg viewBox="0 0 24 24" aria-hidden="true"><rect x="2" y="5" width="20" height="14" rx="2"/><path d="M2 10h20"/><path d="M6 15h4"/></svg>
            <span>Payments</span>
        </a>
        <a class="nav-link ${activeMenu == 'reports' ? 'active' : ''}" href="${ctx}/reports">
            <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M3 3v18h18"/><path d="M8 17v-5M13 17V8M18 17v-9"/></svg>
            <span>Reports</span>
        </a>

        <c:if test="${me.role == 'ADMIN'}">
            <p class="nav-label">Administration</p>
            <div class="nav-group ${activeMenu == 'departments' || activeMenu == 'users' ? 'open' : ''}">
                <a class="nav-link ${activeMenu == 'departments' ? 'active' : ''}" href="${ctx}/departments">
                    <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M3 21h18"/><path d="M5 21V7l7-4 7 4v14"/><path d="M9 21v-5h6v5"/><path d="M10 9h4M12 7v4"/></svg>
                    <span>Departments</span>
                </a>
                <a class="nav-link ${activeMenu == 'users' ? 'active' : ''}" href="${ctx}/users">
                    <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/><path d="M9 12l2 2 4-4"/></svg>
                    <span>User accounts</span>
                </a>
            </div>
        </c:if>
    </nav>

    <div class="sidebar-foot">
        <span class="sidebar-foot-tag">One Platform.<br>Complete Care.</span>
        <span class="sidebar-foot-note">Every patient, visit and payment in one place.</span>
    </div>
</aside>
<div class="sidebar-overlay" id="sidebarOverlay"></div>
