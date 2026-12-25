<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Patient details" />
<c:set var="pageSubtitle" value="Complete profile, medical record and visit history" />
<c:set var="activeMenu" value="patients" />
<c:set var="rec" value="${patient.medicalRecord}" />

<%@ include file="common/header.jsp" %>

<div class="toolbar">
    <a class="btn btn-ghost" href="${ctx}/patients">&larr; Back to patients</a>
    <div class="toolbar-actions">
        <a class="btn btn-outline btn-sm" href="${ctx}/patients?action=edit&id=${patient.id}">Edit patient</a>
        <a class="btn btn-primary btn-sm" href="${ctx}/appointments?action=new&patientId=${patient.id}">Book appointment</a>
        <a class="btn btn-outline btn-sm" href="${ctx}/prescriptions?action=new&patientId=${patient.id}">New prescription</a>
        <form class="inline-form" method="post" action="${ctx}/patients"
              data-confirm="<c:out value='Delete patient ${patient.fullName}? This cannot be undone.'/>">
            <input type="hidden" name="action" value="delete">
            <input type="hidden" name="id" value="${patient.id}">
            <button class="btn btn-danger btn-sm" type="submit">Delete</button>
        </form>
    </div>
</div>

<section class="card profile-card">
    <div class="profile-head">
        <span class="avatar-lg">${patient.initials}</span>
        <div class="profile-title">
            <h2><c:out value="${patient.fullName}"/></h2>
            <p>
                <span class="mono">${patient.patientCode}</span>
                <span class="dot-sep"></span>${patient.gender}
                <span class="dot-sep"></span>${patient.age} years
                <span class="dot-sep"></span><c:out value="${empty patient.bloodGroup ? 'Blood group unknown' : patient.bloodGroup}"/>
            </p>
        </div>
        <div class="profile-badges">
            <span class="badge ${patient.active ? 'badge-green' : 'badge-gray'}">${patient.active ? 'Active' : 'Inactive'}</span>
            <span class="badge badge-gray">Registered ${patient.registeredAt.toLocalDate()}</span>
        </div>
    </div>

    <dl class="detail-grid">
        <div>
            <dt>Date of birth</dt>
            <dd>${patient.dateOfBirthText}</dd>
        </div>
        <div>
            <dt>Phone</dt>
            <dd>${patient.phone}</dd>
        </div>
        <div>
            <dt>Email</dt>
            <dd><c:out value="${empty patient.email ? '-' : patient.email}"/></dd>
        </div>
        <div>
            <dt>Emergency contact</dt>
            <dd>
                <c:choose>
                    <c:when test="${empty patient.emergencyContactName and empty patient.emergencyContactPhone}">-</c:when>
                    <c:otherwise>
                        <c:out value="${patient.emergencyContactName}"/>
                        <c:if test="${not empty patient.emergencyContactPhone}"> &middot; ${patient.emergencyContactPhone}</c:if>
                    </c:otherwise>
                </c:choose>
            </dd>
        </div>
        <div class="span-2">
            <dt>Address</dt>
            <dd><c:out value="${empty patient.address ? '-' : patient.address}"/></dd>
        </div>
    </dl>
</section>

<section class="split-grid">
    <article class="card">
        <div class="card-head">
            <div>
                <h2 class="card-title">Medical record</h2>
                <p class="card-sub">
                    <c:choose>
                        <c:when test="${not empty rec}">Last updated ${rec.lastUpdatedText}<c:if test="${not empty rec.updatedBy}"> by <c:out value="${rec.updatedBy}"/></c:if></c:when>
                        <c:otherwise>Not created yet</c:otherwise>
                    </c:choose>
                </p>
            </div>
            <a class="card-link" href="${ctx}/medical-records?patientId=${patient.id}">Edit record</a>
        </div>
        <div class="card-body">
            <c:choose>
                <c:when test="${empty rec}">
                    <p class="muted">No medical record is attached to this patient yet.</p>
                </c:when>
                <c:otherwise>
                    <dl class="record-list">
                        <div>
                            <dt>Known allergies</dt>
                            <dd><c:out value="${empty rec.allergies ? 'None recorded' : rec.allergies}"/></dd>
                        </div>
                        <div>
                            <dt>Chronic conditions</dt>
                            <dd><c:out value="${empty rec.chronicConditions ? 'None recorded' : rec.chronicConditions}"/></dd>
                        </div>
                        <div>
                            <dt>Past medical history</dt>
                            <dd class="pre"><c:out value="${empty rec.medicalHistory ? 'None recorded' : rec.medicalHistory}"/></dd>
                        </div>
                        <div>
                            <dt>Family history</dt>
                            <dd class="pre"><c:out value="${empty rec.familyHistory ? 'None recorded' : rec.familyHistory}"/></dd>
                        </div>
                        <div>
                            <dt>Notes</dt>
                            <dd class="pre"><c:out value="${empty rec.notes ? '-' : rec.notes}"/></dd>
                        </div>
                    </dl>
                </c:otherwise>
            </c:choose>
        </div>
    </article>

    <article class="card">
        <div class="card-head">
            <div>
                <h2 class="card-title">Appointments</h2>
                <p class="card-sub"><c:choose><c:when test="${empty appointments}">No visits yet</c:when><c:otherwise>Appointments with this patient: ${appointments.size()}</c:otherwise></c:choose></p>
            </div>
            <a class="card-link" href="${ctx}/appointments?action=new&patientId=${patient.id}">Book new</a>
        </div>
        <c:choose>
            <c:when test="${empty appointments}">
                <div class="empty-state">
                    <p>No appointments have been booked for this patient.</p>
                </div>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="table">
                        <thead>
                        <tr>
                            <th>Date &amp; time</th>
                            <th>Doctor</th>
                            <th>Reason</th>
                            <th>Status</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="a" items="${appointments}">
                            <tr>
                                <td>
                                    <div class="person-name">${a.appointmentDateText}</div>
                                    <div class="person-sub">${a.appointmentTimeText}</div>
                                </td>
                                <td>
                                    <div class="person-name"><c:out value="${a.doctor.fullName}"/></div>
                                    <div class="person-sub"><c:out value="${a.doctor.department.name}"/></div>
                                </td>
                                <td><c:out value="${empty a.reason ? '-' : a.reason}"/></td>
                                <td>
                                    <span class="badge ${a.status == 'COMPLETED' ? 'badge-green' : (a.status == 'CANCELLED' ? 'badge-red' : 'badge-blue')}">${a.statusLabel}</span>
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

<section class="split-grid">
    <article class="card">
        <div class="card-head">
            <div>
                <h2 class="card-title">Prescriptions</h2>
                <p class="card-sub"><c:choose><c:when test="${empty prescriptions}">No prescriptions yet</c:when><c:otherwise>Prescriptions issued: ${prescriptions.size()}</c:otherwise></c:choose></p>
            </div>
            <a class="card-link" href="${ctx}/prescriptions?action=new&patientId=${patient.id}">Write new</a>
        </div>
        <c:choose>
            <c:when test="${empty prescriptions}">
                <div class="empty-state">
                    <p>No prescriptions have been written for this patient.</p>
                </div>
            </c:when>
            <c:otherwise>
                <div class="card-body rx-list">
                    <c:forEach var="rx" items="${prescriptions}">
                        <div class="rx-item">
                            <div class="rx-head">
                                <div>
                                    <span class="mono">${rx.code}</span>
                                    <strong><c:out value="${rx.diagnosis}"/></strong>
                                </div>
                                <span class="person-sub">${rx.createdAtText}</span>
                            </div>
                            <p class="person-sub">
                                <c:out value="${rx.doctor.fullName}"/> &middot; ${rx.doctor.department.name}
                                <c:if test="${not empty rx.followUpDate}"> &middot; Follow-up ${rx.followUpDateText}</c:if>
                            </p>
                            <div class="chip-row">
                                <c:forEach var="it" items="${rx.items}">
                                    <span class="chip"><c:out value="${it.medicineName}"/><c:if test="${not empty it.dosage}"> ${it.dosage}</c:if></span>
                                </c:forEach>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </article>

    <article class="card">
        <div class="card-head">
            <div>
                <h2 class="card-title">Invoices</h2>
                <p class="card-sub"><c:choose><c:when test="${empty invoices}">No invoices yet</c:when><c:otherwise>Invoices raised: ${invoices.size()}</c:otherwise></c:choose></p>
            </div>
            <a class="card-link" href="${ctx}/invoices?action=new">Create invoice</a>
        </div>
        <c:choose>
            <c:when test="${empty invoices}">
                <div class="empty-state">
                    <p>No invoices have been raised for this patient.</p>
                </div>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="table">
                        <thead>
                        <tr>
                            <th>Invoice</th>
                            <th class="num">Total</th>
                            <th class="num">Balance</th>
                            <th>Status</th>
                            <th></th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="inv" items="${invoices}">
                            <tr>
                                <td>
                                    <div class="person-name">${inv.invoiceNumber}</div>
                                    <div class="person-sub">${inv.issueDateText}</div>
                                </td>
                                <td class="num">&#8377;<fmt:formatNumber value="${inv.totalAmount}" pattern="#,##0.00" /></td>
                                <td class="num">&#8377;<fmt:formatNumber value="${inv.balance}" pattern="#,##0.00" /></td>
                                <td>
                                    <span class="badge ${inv.status == 'PAID' ? 'badge-green' : (inv.status == 'PARTIAL' ? 'badge-amber' : (inv.status == 'CANCELLED' ? 'badge-gray' : 'badge-red'))}">${inv.statusLabel}</span>
                                </td>
                                <td class="actions-cell">
                                    <c:if test="${inv.payable}">
                                        <a class="btn btn-ghost btn-sm" href="${ctx}/payments?invoiceId=${inv.id}">Pay</a>
                                    </c:if>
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
