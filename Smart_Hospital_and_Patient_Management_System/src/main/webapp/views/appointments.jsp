<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Appointments" />
<c:set var="pageSubtitle" value="Book visits, track consultations and update their status" />
<c:set var="activeMenu" value="appointments" />

<%@ include file="common/header.jsp" %>

<div class="toolbar">
    <form class="filters" method="get" action="${ctx}/appointments" role="search">
        <div class="field-inline field-grow">
            <label class="sr-only" for="keyword">Search appointments</label>
            <input type="search" id="keyword" name="keyword" value="<c:out value='${keyword}'/>"
                   placeholder="Search by patient, doctor, code or reason">
        </div>
        <div class="field-inline">
            <label class="sr-only" for="status">Status</label>
            <select id="status" name="status" data-auto-submit>
                <option value="">All statuses</option>
                <option value="SCHEDULED" ${status == 'SCHEDULED' ? 'selected' : ''}>Scheduled</option>
                <option value="COMPLETED" ${status == 'COMPLETED' ? 'selected' : ''}>Completed</option>
                <option value="CANCELLED" ${status == 'CANCELLED' ? 'selected' : ''}>Cancelled</option>
            </select>
        </div>
        <div class="field-inline">
            <label class="sr-only" for="date">Appointment date</label>
            <input type="date" id="date" name="date" value="${dateText}" data-auto-submit>
        </div>
        <button class="btn btn-outline" type="submit">Filter</button>
        <c:if test="${not empty keyword or not empty status or not empty dateText}">
            <a class="btn btn-ghost" href="${ctx}/appointments">Clear</a>
        </c:if>
    </form>
    <a class="btn btn-primary" href="${ctx}/appointments?action=new">Book appointment</a>
</div>

<section class="card">
    <div class="card-head">
        <div>
            <h2 class="card-title">Appointment schedule</h2>
            <p class="card-sub">Appointments found: <c:out value="${fn:length(appointments)}"/></p>
        </div>
    </div>

    <c:choose>
        <c:when test="${empty appointments}">
            <div class="empty-state">
                <p>No appointments match the selected filters.</p>
                <a class="btn btn-outline btn-sm" href="${ctx}/appointments">Show all appointments</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table class="table">
                    <thead>
                    <tr>
                        <th>Appointment</th>
                        <th>Patient</th>
                        <th>Doctor</th>
                        <th>Reason</th>
                        <th>Status</th>
                        <th class="actions-cell">Actions</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="a" items="${appointments}">
                        <tr>
                            <td>
                                <div class="person-name">${a.appointmentDateText}</div>
                                <div class="person-sub">${a.appointmentTimeText} &middot; ${a.code}</div>
                            </td>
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
                                <div class="cell-text"><c:out value="${empty a.reason ? '-' : a.reason}"/></div>
                            </td>
                            <td>
                                <span class="badge ${a.status == 'COMPLETED' ? 'badge-green' : (a.status == 'CANCELLED' ? 'badge-red' : 'badge-blue')}">${a.statusLabel}</span>
                            </td>
                            <td class="actions-cell">
                                <div class="row-actions">
                                    <c:if test="${a.scheduled}">
                                        <a class="btn btn-ghost btn-sm" href="${ctx}/appointments?action=edit&id=${a.id}">Edit</a>
                                        <form class="inline-form" method="post" action="${ctx}/appointments">
                                            <input type="hidden" name="action" value="complete">
                                            <input type="hidden" name="id" value="${a.id}">
                                            <button class="btn btn-outline btn-sm" type="submit">Mark completed</button>
                                        </form>
                                        <form class="inline-form" method="post" action="${ctx}/appointments"
                                              data-confirm="Cancel this appointment?">
                                            <input type="hidden" name="action" value="cancel">
                                            <input type="hidden" name="id" value="${a.id}">
                                            <button class="btn btn-ghost btn-sm" type="submit">Cancel</button>
                                        </form>
                                    </c:if>
                                    <form class="inline-form" method="post" action="${ctx}/appointments"
                                          data-confirm="Delete appointment ${a.code} permanently?">
                                        <input type="hidden" name="action" value="delete">
                                        <input type="hidden" name="id" value="${a.id}">
                                        <button class="btn btn-danger btn-sm" type="submit">Delete</button>
                                    </form>
                                </div>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</section>

<%@ include file="common/footer.jsp" %>
