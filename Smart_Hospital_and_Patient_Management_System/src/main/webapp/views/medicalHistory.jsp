<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Medical records" />
<c:set var="pageSubtitle" value="Allergies, chronic conditions and history for every patient" />
<c:set var="activeMenu" value="medical-records" />

<%@ include file="common/header.jsp" %>

<c:choose>
    <c:when test="${empty records}">
        <section class="card">
            <div class="empty-state">
                <p>No medical records exist yet. Register a patient to open their medical record.</p>
                <a class="btn btn-outline btn-sm" href="${ctx}/patients?action=new">Register patient</a>
            </div>
        </section>
    </c:when>
    <c:otherwise>
        <div class="record-layout">
            <aside class="card record-nav">
                <div class="card-head">
                    <div>
                        <h2 class="card-title">Patients</h2>
                        <p class="card-sub">Patients on record: ${fn:length(records)}</p>
                    </div>
                </div>
                <div class="record-nav-list">
                    <c:forEach var="r" items="${records}">
                        <a class="record-link ${not empty selectedPatient && selectedPatient.id == r.patient.id ? 'active' : ''}"
                           href="${ctx}/medical-records?patientId=${r.patient.id}">
                            <span class="avatar-sm">${r.patient.initials}</span>
                            <span class="record-link-text">
                                <strong><c:out value="${r.patient.fullName}"/></strong>
                                <small>${r.patient.patientCode} &middot; updated ${r.lastUpdatedText}</small>
                            </span>
                        </a>
                    </c:forEach>
                </div>
            </aside>

            <div class="record-panel">
                <c:choose>
                    <c:when test="${empty selectedPatient}">
                        <section class="card">
                            <div class="empty-state">
                                <p>Select a patient on the left to view and update their medical record.</p>
                            </div>
                        </section>
                    </c:when>
                    <c:otherwise>
                        <section class="card">
                            <div class="card-head">
                                <div class="person">
                                    <span class="avatar-sm">${selectedPatient.initials}</span>
                                    <div>
                                        <h2 class="card-title"><c:out value="${selectedPatient.fullName}"/></h2>
                                        <p class="card-sub">
                                            ${selectedPatient.patientCode} &middot; ${selectedPatient.age} years &middot; ${selectedPatient.gender}
                                            &middot; Last updated ${record.lastUpdatedText}<c:if test="${not empty record.updatedBy}"> by <c:out value="${record.updatedBy}"/></c:if>
                                        </p>
                                    </div>
                                </div>
                                <a class="card-link" href="${ctx}/patients?action=view&id=${selectedPatient.id}">View patient</a>
                            </div>
                        </section>

                        <form class="form" method="post" action="${ctx}/medical-records" data-submit-once>
                            <input type="hidden" name="action" value="update">
                            <input type="hidden" name="patientId" value="${selectedPatient.id}">

                            <section class="card form-card">
                                <div class="card-head">
                                    <div>
                                        <h2 class="card-title">Medical record</h2>
                                        <p class="card-sub">Changes are saved to the patient's single linked medical record.</p>
                                    </div>
                                </div>
                                <div class="card-body">
                                    <div class="form-grid">
                                        <div class="field">
                                            <label for="allergies">Known allergies</label>
                                            <input type="text" id="allergies" name="allergies" maxlength="500"
                                                   placeholder="e.g. Penicillin, dust mites" value="<c:out value='${record.allergies}'/>">
                                        </div>
                                        <div class="field">
                                            <label for="chronicConditions">Chronic conditions</label>
                                            <input type="text" id="chronicConditions" name="chronicConditions" maxlength="500"
                                                   placeholder="e.g. Hypertension, diabetes" value="<c:out value='${record.chronicConditions}'/>">
                                        </div>
                                        <div class="field full">
                                            <label for="medicalHistory">Past medical history</label>
                                            <textarea id="medicalHistory" name="medicalHistory" maxlength="2000"
                                                      placeholder="Surgeries, hospitalisations, long-term medicines"><c:out value="${record.medicalHistory}"/></textarea>
                                        </div>
                                        <div class="field full">
                                            <label for="familyHistory">Family history</label>
                                            <textarea id="familyHistory" name="familyHistory" maxlength="2000"
                                                      placeholder="Relevant conditions among close family members"><c:out value="${record.familyHistory}"/></textarea>
                                        </div>
                                        <div class="field full">
                                            <label for="notes">Additional notes</label>
                                            <textarea id="notes" name="notes" maxlength="2000"
                                                      placeholder="Anything else the care team should know"><c:out value="${record.notes}"/></textarea>
                                        </div>
                                    </div>
                                </div>
                            </section>

                            <div class="form-actions">
                                <button class="btn btn-primary" type="submit">Save medical record</button>
                                <a class="btn btn-ghost" href="${ctx}/medical-records">Clear selection</a>
                            </div>
                        </form>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="common/footer.jsp" %>
