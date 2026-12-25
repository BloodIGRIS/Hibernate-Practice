<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Dashboard" />
<c:set var="pageSubtitle" value="Overview of patients, appointments and billing" />
<c:set var="activeMenu" value="dashboard" />
<c:set var="useCharts" value="true" />

<c:set var="apptLabels"><c:forEach var="l" items="${stats.monthLabels}" varStatus="s"><c:if test="${!s.first}">|</c:if>${l}</c:forEach></c:set>
<c:set var="apptValues"><c:forEach var="v" items="${stats.monthAppointments}" varStatus="s"><c:if test="${!s.first}">|</c:if>${v}</c:forEach></c:set>
<c:set var="revLabels"><c:forEach var="l" items="${stats.monthLabels}" varStatus="s"><c:if test="${!s.first}">|</c:if>${l}</c:forEach></c:set>
<c:set var="revValues"><c:forEach var="v" items="${stats.monthRevenue}" varStatus="s"><c:if test="${!s.first}">|</c:if>${v}</c:forEach></c:set>

<%@ include file="common/header.jsp" %>

<section class="stats-grid" aria-label="Key figures">
    <article class="stat-card">
        <div class="stat-info">
            <span class="stat-label">Total patients</span>
            <strong class="stat-value">${stats.totalPatients}</strong>
            <span class="stat-sub">${stats.totalPrescriptions} prescriptions on record</span>
        </div>
        <span class="stat-icon tone-pine" aria-hidden="true">
            <svg viewBox="0 0 24 24"><path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M22 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></svg>
        </span>
    </article>

    <article class="stat-card">
        <div class="stat-info">
            <span class="stat-label">Doctors</span>
            <strong class="stat-value">${stats.totalDoctors}</strong>
            <span class="stat-sub">Across ${stats.totalDepartments} departments</span>
        </div>
        <span class="stat-icon tone-info" aria-hidden="true">
            <svg viewBox="0 0 24 24"><path d="M4.8 2.3A.3.3 0 1 0 5 2H4a2 2 0 0 0-2 2v5a6 6 0 0 0 6 6 6 6 0 0 0 6-6V4a2 2 0 0 0-2-2h-1a.2.2 0 1 0 .3.3"/><path d="M8 15v1a6 6 0 0 0 6 6 6 6 0 0 0 6-6v-4"/><circle cx="20" cy="10" r="2"/></svg>
        </span>
    </article>

    <article class="stat-card">
        <div class="stat-info">
            <span class="stat-label">Appointments</span>
            <strong class="stat-value">${stats.totalAppointments}</strong>
            <span class="stat-sub">${stats.todayAppointments} today &middot; ${stats.upcomingAppointments} upcoming</span>
        </div>
        <span class="stat-icon tone-amber" aria-hidden="true">
            <svg viewBox="0 0 24 24"><rect x="3" y="4" width="18" height="18" rx="2"/><path d="M16 2v4M8 2v4M3 10h18"/></svg>
        </span>
    </article>

    <article class="stat-card">
        <div class="stat-info">
            <span class="stat-label">Revenue collected</span>
            <strong class="stat-value">&#8377;<fmt:formatNumber value="${stats.totalRevenue}" pattern="#,##0" /></strong>
            <span class="stat-sub">&#8377;<fmt:formatNumber value="${stats.pendingRevenue}" pattern="#,##0" /> still pending</span>
        </div>
        <span class="stat-icon tone-green" aria-hidden="true">
            <svg viewBox="0 0 24 24"><path d="M6 3h12"/><path d="M6 8h12"/><path d="m6 13 8.5 8"/><path d="M6 13h3"/><path d="M9 13c6.667 0 6.667-10 0-10"/></svg>
        </span>
    </article>
</section>

<section class="quick-actions" aria-labelledby="quickActionsTitle">
    <h2 class="quick-title" id="quickActionsTitle">Quick actions</h2>
    <div class="quick-grid">
        <a class="quick-action" href="${ctx}/patients?action=new">
            <span class="quick-icon" aria-hidden="true">
                <svg viewBox="0 0 24 24"><path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M19 8v6M22 11h-6"/></svg>
            </span>
            <span class="quick-text">
                <strong>Register patient</strong>
                <small>Add a new patient record</small>
            </span>
            <svg class="quick-arrow" viewBox="0 0 24 24" aria-hidden="true"><path d="M5 12h14M13 6l6 6-6 6"/></svg>
        </a>
        <a class="quick-action" href="${ctx}/appointments?action=new">
            <span class="quick-icon" aria-hidden="true">
                <svg viewBox="0 0 24 24"><rect x="3" y="4" width="18" height="18" rx="2"/><path d="M16 2v4M8 2v4M3 10h18"/><path d="M12 14v4M10 16h4"/></svg>
            </span>
            <span class="quick-text">
                <strong>Book appointment</strong>
                <small>Schedule a consultation</small>
            </span>
            <svg class="quick-arrow" viewBox="0 0 24 24" aria-hidden="true"><path d="M5 12h14M13 6l6 6-6 6"/></svg>
        </a>
        <a class="quick-action" href="${ctx}/prescriptions?action=new">
            <span class="quick-icon" aria-hidden="true">
                <svg viewBox="0 0 24 24"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><path d="M14 2v6h6"/><path d="M9 13h6M9 17h4"/></svg>
            </span>
            <span class="quick-text">
                <strong>Write prescription</strong>
                <small>Diagnosis, medicines and advice</small>
            </span>
            <svg class="quick-arrow" viewBox="0 0 24 24" aria-hidden="true"><path d="M5 12h14M13 6l6 6-6 6"/></svg>
        </a>
        <a class="quick-action" href="${ctx}/invoices?action=new">
            <span class="quick-icon" aria-hidden="true">
                <svg viewBox="0 0 24 24"><path d="M4 2v20l2-1 2 1 2-1 2 1 2-1 2 1 2-1 2 1V2l-2 1-2-1-2 1-2-1-2 1-2-1-2 1z"/><path d="M8 7h8M8 11h8M8 15h5"/></svg>
            </span>
            <span class="quick-text">
                <strong>Create invoice</strong>
                <small>Raise a bill for a patient</small>
            </span>
            <svg class="quick-arrow" viewBox="0 0 24 24" aria-hidden="true"><path d="M5 12h14M13 6l6 6-6 6"/></svg>
        </a>
    </div>
</section>

<section class="charts-grid" aria-label="Trends">
    <article class="card chart-card">
        <div class="card-head">
            <div>
                <h2 class="card-title">Appointments per month</h2>
                <p class="card-sub">Last six months</p>
            </div>
        </div>
        <div class="chart-box">
            <canvas id="appointmentChart" role="img" aria-label="Bar chart of appointments per month"
                    data-chart="bar" data-color="#1b6650" data-format="number"
                    data-labels="${apptLabels}" data-values="${apptValues}"></canvas>
        </div>
    </article>

    <article class="card chart-card">
        <div class="card-head">
            <div>
                <h2 class="card-title">Revenue collected</h2>
                <p class="card-sub">Payments received per month</p>
            </div>
        </div>
        <div class="chart-box">
            <canvas id="revenueChart" role="img" aria-label="Line chart of revenue collected per month"
                    data-chart="line" data-color="#a8631a" data-format="currency"
                    data-labels="${revLabels}" data-values="${revValues}"></canvas>
        </div>
    </article>

    <article class="card chart-card">
        <div class="card-head">
            <div>
                <h2 class="card-title">Appointment status</h2>
                <p class="card-sub">All appointments</p>
            </div>
        </div>
        <div class="chart-box chart-box-doughnut">
            <canvas id="statusChart" role="img" aria-label="Doughnut chart of appointment status"
                    data-chart="doughnut" data-format="number"
                    data-labels="Scheduled|Completed|Cancelled"
                    data-values="${stats.scheduledAppointments}|${stats.completedAppointments}|${stats.cancelledAppointments}"
                    data-colors="#1d5b79|#0d6b46|#b3261e"></canvas>
        </div>
    </article>
</section>

<section class="split-grid">
    <article class="card">
        <div class="card-head">
            <div>
                <h2 class="card-title">Upcoming appointments</h2>
                <p class="card-sub">Next scheduled visits</p>
            </div>
            <a class="card-link" href="${ctx}/appointments?status=SCHEDULED">View all</a>
        </div>
        <c:choose>
            <c:when test="${empty upcomingAppointments}">
                <div class="empty-state">
                    <p>No upcoming appointments are scheduled.</p>
                    <a class="btn btn-outline btn-sm" href="${ctx}/appointments?action=new">Book an appointment</a>
                </div>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="table">
                        <thead>
                        <tr>
                            <th>Patient</th>
                            <th>Doctor</th>
                            <th>Date &amp; time</th>
                            <th>Status</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="a" items="${upcomingAppointments}">
                            <tr>
                                <td>
                                    <div class="person">
                                        <span class="avatar-sm">${a.patient.initials}</span>
                                        <div>
                                            <div class="person-name"><c:out value="${a.patient.fullName}"/></div>
                                            <div class="person-sub">${a.patient.patientCode}</div>
                                        </div>
                                    </div>
                                </td>
                                <td>
                                    <div class="person-name"><c:out value="${a.doctor.fullName}"/></div>
                                    <div class="person-sub"><c:out value="${a.doctor.department.name}"/></div>
                                </td>
                                <td>
                                    <div class="person-name">${a.appointmentDateText}</div>
                                    <div class="person-sub">${a.appointmentTimeText}</div>
                                </td>
                                <td><span class="badge badge-blue">${a.statusLabel}</span></td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </article>

    <article class="card">
        <div class="card-head">
            <div>
                <h2 class="card-title">Recent invoices</h2>
                <p class="card-sub">Latest billing activity</p>
            </div>
            <a class="card-link" href="${ctx}/invoices">View all</a>
        </div>
        <c:choose>
            <c:when test="${empty recentInvoices}">
                <div class="empty-state">
                    <p>No invoices have been raised yet.</p>
                    <a class="btn btn-outline btn-sm" href="${ctx}/invoices?action=new">Create an invoice</a>
                </div>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="table">
                        <thead>
                        <tr>
                            <th>Invoice</th>
                            <th>Patient</th>
                            <th class="num">Total</th>
                            <th>Status</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="inv" items="${recentInvoices}">
                            <tr>
                                <td>
                                    <div class="person-name">${inv.invoiceNumber}</div>
                                    <div class="person-sub">${inv.issueDateText}</div>
                                </td>
                                <td><c:out value="${inv.patient.fullName}"/></td>
                                <td class="num">&#8377;<fmt:formatNumber value="${inv.totalAmount}" pattern="#,##0.00" /></td>
                                <td>
                                    <span class="badge ${inv.status == 'PAID' ? 'badge-green' : (inv.status == 'PARTIAL' ? 'badge-amber' : (inv.status == 'CANCELLED' ? 'badge-gray' : 'badge-red'))}">${inv.statusLabel}</span>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </article>
</section>

<%@ include file="common/footer.jsp" %>
