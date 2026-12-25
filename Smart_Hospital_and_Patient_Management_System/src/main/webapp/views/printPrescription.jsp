<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="rx" value="${prescription}" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${rx.code} &middot; Prescription &middot; OneVistaCare</title>
    <meta name="description" content="Prescription sheet from OneVistaCare (OVC).">
    <link rel="icon" type="image/svg+xml" href="${ctx}/images/favicon.svg">
    <link rel="stylesheet" href="${ctx}/css/base.css">
    <link rel="stylesheet" href="${ctx}/css/components.css">
    <link rel="stylesheet" href="${ctx}/css/prescription-print.css">
</head>
<body class="rx-print-body">
<div class="rx-toolbar no-print">
    <a class="btn btn-ghost" href="${ctx}/prescriptions">&larr; Back to prescriptions</a>
    <span class="rx-toolbar-note">Patient copy &middot; review the sheet, then print</span>
    <button class="btn btn-primary" type="button" data-print>Print prescription</button>
</div>

<article class="rx-sheet" aria-label="Prescription ${rx.code}">
    <header class="rx-head">
        <div class="rx-hospital">
            <span class="rx-logo" aria-hidden="true">
                <svg viewBox="0 0 24 24" width="24" height="24" fill="none">
                    <path d="M19.2 7.1A8.6 8.6 0 1 0 19.2 16.9" stroke="#F7F5EE" stroke-width="2.2" stroke-linecap="round"/>
                    <path d="M8.4 12.1l2.5 2.4 4.7-4.8" stroke="#F0A092" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"/>
                </svg>
            </span>
            <div>
                <div class="rx-hospital-name">OneVistaCare</div>
                <div class="rx-hospital-sub">One Platform. Complete Care. &middot; Outpatient prescription</div>
            </div>
        </div>
        <div class="rx-head-right">
            <div class="rx-doc-kind">Prescription</div>
            <div class="rx-code">${rx.code}</div>
            <div class="rx-issued">Issued ${rx.createdAtText}</div>
        </div>
    </header>

    <section class="rx-meta">
        <div class="rx-meta-block">
            <div class="rx-meta-label">Patient</div>
            <div class="rx-meta-name"><c:out value="${rx.patient.fullName}"/></div>
            <div class="rx-meta-line">
                ${rx.patient.patientCode} &middot; ${rx.patient.age} yrs &middot; <c:out value="${rx.patient.gender}"/>
                <c:if test="${not empty rx.patient.bloodGroup}">
                    &middot; Blood group <c:out value="${rx.patient.bloodGroup}"/>
                </c:if>
            </div>
            <c:if test="${not empty rx.patient.phone}">
                <div class="rx-meta-line">Phone: <c:out value="${rx.patient.phone}"/></div>
            </c:if>
            <c:if test="${not empty rx.patient.address}">
                <div class="rx-meta-line"><c:out value="${rx.patient.address}"/></div>
            </c:if>
        </div>
        <div class="rx-meta-block">
            <div class="rx-meta-label">Prescribed by</div>
            <div class="rx-meta-name"><c:out value="${rx.doctor.fullName}"/></div>
            <div class="rx-meta-line"><c:out value="${rx.doctor.qualification}"/></div>
            <div class="rx-meta-line">
                <c:out value="${rx.doctor.department.name}"/>
                <c:if test="${not empty rx.doctor.specializationNames}">
                    &middot; <c:out value="${rx.doctor.specializationNames}"/>
                </c:if>
            </div>
            <div class="rx-meta-line">Doctor ID: ${rx.doctor.doctorCode}</div>
        </div>
    </section>

    <section class="rx-section">
        <h2 class="rx-section-title">Diagnosis</h2>
        <p class="rx-diagnosis"><c:out value="${rx.diagnosis}"/></p>
    </section>

    <section class="rx-section">
        <h2 class="rx-section-title">Medicines prescribed</h2>
        <div class="rx-table-wrap">
            <table class="rx-table">
                <thead>
                <tr>
                    <th>#</th>
                    <th>Medicine</th>
                    <th>Dosage</th>
                    <th>Frequency</th>
                    <th>Duration</th>
                    <th>Instructions</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="it" items="${rx.items}" varStatus="st">
                    <tr>
                        <td class="rx-idx">${st.count}</td>
                        <td class="rx-med"><c:out value="${it.medicineName}"/></td>
                        <td><c:out value="${empty it.dosage ? '-' : it.dosage}"/></td>
                        <td><c:out value="${empty it.frequency ? '-' : it.frequency}"/></td>
                        <td><c:out value="${empty it.duration ? '-' : it.duration}"/></td>
                        <td><c:out value="${empty it.instructions ? '-' : it.instructions}"/></td>
                    </tr>
                </c:forEach>
                <c:if test="${empty rx.items}">
                    <tr>
                        <td colspan="6" class="rx-empty">No medicines were recorded on this prescription.</td>
                    </tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </section>

    <c:if test="${not empty rx.advice}">
        <section class="rx-section">
            <h2 class="rx-section-title">Advice &amp; instructions</h2>
            <p class="rx-advice-box"><c:out value="${rx.advice}"/></p>
        </section>
    </c:if>

    <c:if test="${not empty rx.followUpDate}">
        <div class="rx-followup">Follow-up visit on <strong>${rx.followUpDateText}</strong></div>
    </c:if>

    <footer class="rx-foot">
        <div class="rx-foot-left">
            <p class="rx-foot-note">This prescription is issued to the patient named above only. Take medicines exactly as directed and complete the prescribed course. In case of a severe reaction or an emergency, report to the hospital immediately.</p>
            <p class="rx-brandline">OneVistaCare (OVC) &middot; One Platform. Complete Care.</p>
        </div>
        <div class="rx-sign">
            <div class="rx-sign-space"></div>
            <div class="rx-sign-line">
                <strong><c:out value="${rx.doctor.fullName}"/></strong>
                <small><c:out value="${rx.doctor.qualification}"/></small>
                <small>Signature &middot; ${rx.createdAtText}</small>
            </div>
        </div>
    </footer>
</article>

<script src="${ctx}/js/script.js"></script>
</body>
</html>
