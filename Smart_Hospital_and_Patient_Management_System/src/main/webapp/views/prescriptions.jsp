<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Prescriptions" />
<c:set var="pageSubtitle" value="Diagnoses, medicines and follow-up advice" />
<c:set var="activeMenu" value="prescriptions" />
<c:if test="${showForm}">
    <c:set var="useValidation" value="true" />
</c:if>

<%@ include file="common/header.jsp" %>

<c:choose>
    <c:when test="${showForm}">
        <div class="toolbar">
            <a class="btn btn-ghost" href="${ctx}/prescriptions">&larr; Back to prescriptions</a>
            <c:if test="${formAction == 'update'}">
                <a class="btn btn-outline" href="${ctx}/prescriptions?action=print&id=${prescription.id}" target="_blank" rel="noopener">Print prescription</a>
            </c:if>
        </div>

        <form class="form" method="post" action="${ctx}/prescriptions" data-validate data-medicine-form data-submit-once id="prescriptionForm">
            <input type="hidden" name="action" value="${formAction}">
            <c:if test="${formAction == 'update'}">
                <input type="hidden" name="id" value="${prescription.id}">
            </c:if>

            <section class="card form-card">
                <div class="card-head">
                    <div>
                        <h2 class="card-title">${formAction == 'update' ? 'Edit prescription' : 'Write a new prescription'}</h2>
                        <p class="card-sub">
                            <c:choose>
                                <c:when test="${formAction == 'update'}">${prescription.code} &middot; Update the diagnosis, medicines or advice.</c:when>
                                <c:otherwise>A prescription code is generated automatically when you save.</c:otherwise>
                            </c:choose>
                        </p>
                    </div>
                    <c:if test="${formAction == 'update'}">
                        <span class="badge badge-blue">Medicines &middot; ${prescription.itemCount}</span>
                    </c:if>
                </div>
                <div class="card-body">
                    <div class="form-grid">
                        <div class="field">
                            <label for="patientId">Patient</label>
                            <select id="patientId" name="patientId" required>
                                <option value="">Select patient</option>
                                <c:forEach var="p" items="${patients}">
                                    <option value="${p.id}"
                                        ${(not empty param.patientId && param.patientId == p.id) or (not empty prescription.patient && prescription.patient.id == p.id) ? 'selected' : ''}>
                                        <c:out value="${p.fullName}"/> (${p.patientCode})
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="field">
                            <label for="doctorId">Prescribing doctor</label>
                            <select id="doctorId" name="doctorId" required>
                                <option value="">Select doctor</option>
                                <c:forEach var="d" items="${doctors}">
                                    <option value="${d.id}"
                                        ${(not empty param.doctorId && param.doctorId == d.id) or (not empty prescription.doctor && prescription.doctor.id == d.id) ? 'selected' : ''}>
                                        <c:out value="${d.fullName}"/> &ndash; <c:out value="${d.department.name}"/>
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="field full">
                            <label for="diagnosis">Diagnosis</label>
                            <input type="text" id="diagnosis" name="diagnosis" required maxlength="255"
                                   placeholder="e.g. Acute pharyngitis" value="<c:out value='${prescription.diagnosis}'/>">
                        </div>
                        <div class="field full">
                            <label for="advice">Advice for the patient <span class="optional">(optional)</span></label>
                            <textarea id="advice" name="advice" maxlength="1000"
                                      placeholder="e.g. Plenty of fluids, rest for three days, return if fever persists"><c:out value="${prescription.advice}"/></textarea>
                        </div>
                        <div class="field">
                            <label for="followUpDate">Follow-up date <span class="optional">(optional)</span></label>
                            <input type="date" id="followUpDate" name="followUpDate" value="${prescription.followUpDate}">
                        </div>
                    </div>
                </div>
            </section>

            <section class="card form-card">
                <div class="card-head">
                    <div>
                        <h2 class="card-title">Medicines</h2>
                        <p class="card-sub">Add each medicine on its own line. Fully empty lines are ignored.</p>
                    </div>
                    <button class="btn btn-outline btn-sm" type="button" data-add-medicine>Add medicine</button>
                </div>
                <div class="table-wrap">
                    <table class="table med-table">
                        <thead>
                        <tr>
                            <th>Medicine name</th>
                            <th>Dosage</th>
                            <th>Frequency</th>
                            <th>Duration</th>
                            <th>Instructions</th>
                            <th><span class="sr-only">Remove</span></th>
                        </tr>
                        </thead>
                        <tbody id="medicineRows">
                        <c:forEach var="it" items="${prescription.items}" varStatus="st">
                            <tr class="med-row">
                                <td>
                                    <label class="sr-only" for="medicineName${st.index}">Medicine name</label>
                                    <input type="text" id="medicineName${st.index}" name="medicineName" maxlength="120"
                                           placeholder="e.g. Azithromycin 500" value="<c:out value='${it.medicineName}'/>">
                                </td>
                                <td>
                                    <label class="sr-only" for="dosage${st.index}">Dosage</label>
                                    <input type="text" id="dosage${st.index}" name="dosage" maxlength="60"
                                           placeholder="e.g. 500 mg" value="<c:out value='${it.dosage}'/>">
                                </td>
                                <td>
                                    <label class="sr-only" for="frequency${st.index}">Frequency</label>
                                    <input type="text" id="frequency${st.index}" name="frequency" maxlength="60"
                                           placeholder="e.g. 1-0-1 after food" value="<c:out value='${it.frequency}'/>">
                                </td>
                                <td>
                                    <label class="sr-only" for="duration${st.index}">Duration</label>
                                    <input type="text" id="duration${st.index}" name="duration" maxlength="60"
                                           placeholder="e.g. 5 days" value="<c:out value='${it.duration}'/>">
                                </td>
                                <td>
                                    <label class="sr-only" for="instructions${st.index}">Instructions</label>
                                    <input type="text" id="instructions${st.index}" name="instructions" maxlength="255"
                                           placeholder="e.g. With warm water" value="<c:out value='${it.instructions}'/>">
                                </td>
                                <td class="row-remove">
                                    <button class="btn btn-ghost btn-sm" type="button" data-remove-row aria-label="Remove this medicine"><svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" aria-hidden="true"><path d="M6 6l12 12M18 6L6 18"/></svg></button>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </section>

            <div class="form-actions">
                <button class="btn btn-primary" type="submit">${formAction == 'update' ? 'Save changes' : 'Save prescription'}</button>
                <a class="btn btn-ghost" href="${ctx}/prescriptions">Cancel</a>
            </div>
        </form>

        <template id="medicineRowTemplate">
            <tr class="med-row">
                <td>
                    <label class="sr-only">Medicine name</label>
                    <input type="text" name="medicineName" maxlength="120" placeholder="e.g. Azithromycin 500">
                </td>
                <td>
                    <label class="sr-only">Dosage</label>
                    <input type="text" name="dosage" maxlength="60" placeholder="e.g. 500 mg">
                </td>
                <td>
                    <label class="sr-only">Frequency</label>
                    <input type="text" name="frequency" maxlength="60" placeholder="e.g. 1-0-1 after food">
                </td>
                <td>
                    <label class="sr-only">Duration</label>
                    <input type="text" name="duration" maxlength="60" placeholder="e.g. 5 days">
                </td>
                <td>
                    <label class="sr-only">Instructions</label>
                    <input type="text" name="instructions" maxlength="255" placeholder="e.g. With warm water">
                </td>
                <td class="row-remove">
                    <button class="btn btn-ghost btn-sm" type="button" data-remove-row aria-label="Remove this medicine"><svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" aria-hidden="true"><path d="M6 6l12 12M18 6L6 18"/></svg></button>
                </td>
            </tr>
        </template>
    </c:when>
    <c:otherwise>
        <div class="toolbar">
            <form class="filters" method="get" action="${ctx}/prescriptions" role="search">
                <div class="field-inline field-grow">
                    <label class="sr-only" for="keyword">Search prescriptions</label>
                    <input type="search" id="keyword" name="keyword" value="<c:out value='${keyword}'/>"
                           placeholder="Search by code, patient, doctor or diagnosis">
                </div>
                <button class="btn btn-outline" type="submit">Search</button>
                <c:if test="${not empty keyword}">
                    <a class="btn btn-ghost" href="${ctx}/prescriptions">Clear</a>
                </c:if>
            </form>
            <a class="btn btn-primary" href="${ctx}/prescriptions?action=new">New prescription</a>
        </div>

        <section class="card">
            <div class="card-head">
                <div>
                    <h2 class="card-title">Issued prescriptions</h2>
                    <p class="card-sub">Prescriptions found: <c:out value="${fn:length(prescriptions)}"/></p>
                </div>
            </div>

            <c:choose>
                <c:when test="${empty prescriptions}">
                    <div class="empty-state">
                        <p>No prescriptions match your search.</p>
                        <a class="btn btn-outline btn-sm" href="${ctx}/prescriptions">Show all prescriptions</a>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="table-wrap">
                        <table class="table">
                            <thead>
                            <tr>
                                <th>Prescription</th>
                                <th>Patient</th>
                                <th>Doctor</th>
                                <th>Diagnosis</th>
                                <th>Medicines</th>
                                <th>Follow-up</th>
                                <th class="actions-cell">Actions</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="rx" items="${prescriptions}">
                                <tr>
                                    <td>
                                        <div class="person-name mono">${rx.code}</div>
                                        <div class="person-sub">${rx.createdAtText}</div>
                                    </td>
                                    <td>
                                        <div class="person-name"><c:out value="${rx.patient.fullName}"/></div>
                                        <div class="person-sub">${rx.patient.patientCode}</div>
                                    </td>
                                    <td>
                                        <div class="person-name"><c:out value="${rx.doctor.fullName}"/></div>
                                        <div class="person-sub"><c:out value="${rx.doctor.department.name}"/></div>
                                    </td>
                                    <td><div class="cell-text"><c:out value="${rx.diagnosis}"/></div></td>
                                    <td>
                                        <div class="chip-row">
                                            <c:forEach var="it" items="${rx.items}">
                                                <span class="chip"><c:out value="${it.medicineName}"/></span>
                                            </c:forEach>
                                        </div>
                                    </td>
                                    <td class="muted">${empty rx.followUpDate ? '-' : rx.followUpDateText}</td>
                                    <td class="actions-cell">
                                        <div class="row-actions">
                                            <a class="btn btn-outline btn-sm" href="${ctx}/prescriptions?action=print&id=${rx.id}" target="_blank" rel="noopener">Print</a>
                                            <a class="btn btn-ghost btn-sm" href="${ctx}/prescriptions?action=edit&id=${rx.id}">Edit</a>
                                            <form class="inline-form" method="post" action="${ctx}/prescriptions"
                                                  data-confirm="Delete prescription ${rx.code}? This cannot be undone.">
                                                <input type="hidden" name="action" value="delete">
                                                <input type="hidden" name="id" value="${rx.id}">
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
    </c:otherwise>
</c:choose>

<%@ include file="common/footer.jsp" %>
