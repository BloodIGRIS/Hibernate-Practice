<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Reports" />
<c:set var="pageSubtitle" value="Appointment activity and billing for a chosen period" />
<c:set var="activeMenu" value="reports" />
<c:set var="useCharts" value="true" />

<c:set var="doctorLabels"><c:forEach var="e" items="${doctorCounts}" varStatus="s"><c:if test="${!s.first}">|</c:if><c:out value="${e.key}"/></c:forEach></c:set>
<c:set var="doctorValues"><c:forEach var="e" items="${doctorCounts}" varStatus="s"><c:if test="${!s.first}">|</c:if>${e.value}</c:forEach></c:set>
<c:set var="deptLabels"><c:forEach var="e" items="${departmentCounts}" varStatus="s"><c:if test="${!s.first}">|</c:if><c:out value="${e.key}"/></c:forEach></c:set>
<c:set var="deptValues"><c:forEach var="e" items="${departmentCounts}" varStatus="s"><c:if test="${!s.first}">|</c:if>${e.value}</c:forEach></c:set>

<%@ include file="common/header.jsp" %>

<div class="toolbar no-print">
    <form class="filters" method="get" action="${ctx}/reports">
        <div class="field-inline">
            <label for="from">From</label>
            <input type="date" id="from" name="from" value="${fromDate}">
        </div>
        <div class="field-inline">
            <label for="to">To</label>
            <input type="date" id="to" name="to" value="${toDate}">
        </div>
        <button class="btn btn-primary" type="submit">Generate report</button>
        <a class="btn btn-ghost" href="${ctx}/reports">Reset</a>
    </form>
    <button class="btn btn-outline" type="button" data-print>Print report</button>
</div>

<p class="report-period">Report period: <strong>${fromDate}</strong> to <strong>${toDate}</strong></p>

<section class="stats-grid stats-grid-4" aria-label="Appointment summary">
    <article class="stat-card">
        <div class="stat-info">
            <span class="stat-label">Total appointments</span>
            <strong class="stat-value">${totalAppointments}</strong>
            <span class="stat-sub">Within the selected period</span>
        </div>
        <span class="stat-icon tone-pine" aria-hidden="true">
            <svg viewBox="0 0 24 24"><rect x="3" y="4" width="18" height="18" rx="2"/><path d="M16 2v4M8 2v4M3 10h18"/></svg>
        </span>
    </article>
    <article class="stat-card">
        <div class="stat-info">
            <span class="stat-label">Completed</span>
            <strong class="stat-value">${completedCount}</strong>
            <span class="stat-sub">Visits finished</span>
        </div>
        <span class="stat-icon tone-green" aria-hidden="true">
            <svg viewBox="0 0 24 24"><path d="M20 6L9 17l-5-5"/></svg>
        </span>
    </article>
    <article class="stat-card">
        <div class="stat-info">
            <span class="stat-label">Scheduled</span>
            <strong class="stat-value">${scheduledCount}</strong>
            <span class="stat-sub">Still upcoming or pending</span>
        </div>
        <span class="stat-icon tone-info" aria-hidden="true">
            <svg viewBox="0 0 24 24"><circle cx="12" cy="12" r="10"/><path d="M12 6v6l4 2"/></svg>
        </span>
    </article>
    <article class="stat-card">
        <div class="stat-info">
            <span class="stat-label">Cancelled</span>
            <strong class="stat-value">${cancelledCount}</strong>
            <span class="stat-sub">Did not go ahead</span>
        </div>
        <span class="stat-icon tone-red" aria-hidden="true">
            <svg viewBox="0 0 24 24"><circle cx="12" cy="12" r="10"/><path d="M15 9l-6 6M9 9l6 6"/></svg>
        </span>
    </article>
</section>

<section class="stats-grid stats-grid-2" aria-label="Billing summary">
    <article class="stat-card">
        <div class="stat-info">
            <span class="stat-label">Billed in period</span>
            <strong class="stat-value">&#8377;<fmt:formatNumber value="${billedAmount}" pattern="#,##0.00" /></strong>
            <span class="stat-sub">Invoices issued between ${fromDate} and ${toDate}</span>
        </div>
        <span class="stat-icon tone-amber" aria-hidden="true">
            <svg viewBox="0 0 24 24"><path d="M4 2v20l2-1 2 1 2-1 2 1 2-1 2 1 2-1 2 1V2l-2 1-2-1-2 1-2-1-2 1-2-1-2 1z"/></svg>
        </span>
    </article>
    <article class="stat-card">
        <div class="stat-info">
            <span class="stat-label">Collected in period</span>
            <strong class="stat-value">&#8377;<fmt:formatNumber value="${collectedAmount}" pattern="#,##0.00" /></strong>
            <span class="stat-sub">Payments received between ${fromDate} and ${toDate}</span>
        </div>
        <span class="stat-icon tone-green" aria-hidden="true">
            <svg viewBox="0 0 24 24"><path d="M6 3h12"/><path d="M6 8h12"/><path d="m6 13 8.5 8"/><path d="M6 13h3"/><path d="M9 13c6.667 0 6.667-10 0-10"/></svg>
        </span>
    </article>
</section>

<section class="charts-grid" aria-label="Report charts">
    <article class="card chart-card">
        <div class="card-head">
            <div>
                <h2 class="card-title">Appointment status</h2>
                <p class="card-sub">${fromDate} to ${toDate}</p>
            </div>
        </div>
        <div class="chart-box chart-box-doughnut">
            <canvas id="reportStatusChart" role="img" aria-label="Doughnut chart of appointment status"
                    data-chart="doughnut" data-format="number"
                    data-labels="Scheduled|Completed|Cancelled"
                    data-values="${scheduledCount}|${completedCount}|${cancelledCount}"
                    data-colors="#1d5b79|#0d6b46|#b3261e"></canvas>
        </div>
    </article>

    <article class="card chart-card">
        <div class="card-head">
            <div>
                <h2 class="card-title">Appointments by doctor</h2>
                <p class="card-sub">${fromDate} to ${toDate}</p>
            </div>
        </div>
        <div class="chart-box">
            <canvas id="reportDoctorChart" role="img" aria-label="Bar chart of appointments by doctor"
                    data-chart="bar" data-color="#1b6650" data-format="number"
                    data-labels="${doctorLabels}" data-values="${doctorValues}"></canvas>
        </div>
    </article>

    <article class="card chart-card">
        <div class="card-head">
            <div>
                <h2 class="card-title">Appointments by department</h2>
                <p class="card-sub">All time</p>
            </div>
        </div>
        <div class="chart-box">
            <canvas id="reportDepartmentChart" role="img" aria-label="Bar chart of appointments by department"
                    data-chart="bar" data-color="#1d5b79" data-format="number"
                    data-labels="${deptLabels}" data-values="${deptValues}"></canvas>
        </div>
    </article>
</section>

<section class="split-grid">
    <article class="card">
        <div class="card-head">
            <div>
                <h2 class="card-title">Doctor breakdown</h2>
                <p class="card-sub">Appointments per doctor for the period</p>
            </div>
        </div>
        <c:choose>
            <c:when test="${empty doctorCounts}">
                <div class="empty-state"><p>No appointments were booked in this period.</p></div>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="table">
                        <thead>
                        <tr><th>Doctor</th><th class="num">Appointments</th></tr>
                        </thead>
                        <tbody>
                        <c:forEach var="e" items="${doctorCounts}">
                            <tr>
                                <td><c:out value="${e.key}"/></td>
                                <td class="num">${e.value}</td>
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
                <h2 class="card-title">Department breakdown</h2>
                <p class="card-sub">All-time distribution</p>
            </div>
        </div>
        <c:choose>
            <c:when test="${empty departmentCounts}">
                <div class="empty-state"><p>No departmental appointments exist yet.</p></div>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="table">
                        <thead>
                        <tr><th>Department</th><th class="num">Appointments</th></tr>
                        </thead>
                        <tbody>
                        <c:forEach var="e" items="${departmentCounts}">
                            <tr>
                                <td><c:out value="${e.key}"/></td>
                                <td class="num">${e.value}</td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </article>
</section>

<section aria-label="Status breakdown">
    <article class="card">
        <div class="card-head">
            <div>
                <h2 class="card-title">Status breakdown</h2>
                <p class="card-sub">${fromDate} to ${toDate}</p>
            </div>
        </div>
        <div class="table-wrap">
            <table class="table">
                <thead>
                <tr><th>Status</th><th class="num">Appointments</th><th class="num">Share</th></tr>
                </thead>
                <tbody>
                <tr>
                    <td><span class="badge badge-blue">Scheduled</span></td>
                    <td class="num">${scheduledCount}</td>
                    <td class="num"><c:choose><c:when test="${totalAppointments == 0}">0%</c:when><c:otherwise><fmt:formatNumber value="${scheduledCount * 100 / totalAppointments}" pattern="0" />%</c:otherwise></c:choose></td>
                </tr>
                <tr>
                    <td><span class="badge badge-green">Completed</span></td>
                    <td class="num">${completedCount}</td>
                    <td class="num"><c:choose><c:when test="${totalAppointments == 0}">0%</c:when><c:otherwise><fmt:formatNumber value="${completedCount * 100 / totalAppointments}" pattern="0" />%</c:otherwise></c:choose></td>
                </tr>
                <tr>
                    <td><span class="badge badge-red">Cancelled</span></td>
                    <td class="num">${cancelledCount}</td>
                    <td class="num"><c:choose><c:when test="${totalAppointments == 0}">0%</c:when><c:otherwise><fmt:formatNumber value="${cancelledCount * 100 / totalAppointments}" pattern="0" />%</c:otherwise></c:choose></td>
                </tr>
                </tbody>
            </table>
        </div>
    </article>
</section>

<%@ include file="common/footer.jsp" %>
