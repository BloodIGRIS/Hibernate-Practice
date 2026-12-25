<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="isEdit" value="${not empty appointment && not empty appointment.id}" />
<c:set var="pageTitle" value="${isEdit ? 'Edit appointment' : 'Book appointment'}" />
<c:set var="pageSubtitle" value="${isEdit ? 'Reschedule or update the reason for this visit' : 'Schedule a consultation for a registered or first-time patient'}" />
<c:set var="activeMenu" value="appointments" />
<c:set var="useValidation" value="true" />
<c:set var="pageCss" value="appointment" />
<c:set var="newPatientMode" value="${not isEdit and param.patientMode == 'new'}" />

<%@ include file="common/header.jsp" %>

<div class="toolbar">
    <a class="btn btn-ghost" href="${ctx}/appointments">&larr; Back to appointments</a>
</div>

<form class="form" method="post" action="${ctx}/appointments" data-validate data-submit-once ${not isEdit ? 'data-booking-mode-form' : ''}>
    <input type="hidden" name="action" value="${isEdit ? 'update' : 'create'}">
    <c:if test="${isEdit}">
        <input type="hidden" name="id" value="${appointment.id}">
    </c:if>

    <section class="card form-card">
        <div class="card-head">
            <div>
                <h2 class="card-title">${isEdit ? 'Appointment details' : 'Who is visiting?'}</h2>
                <p class="card-sub">
                    <c:choose>
                        <c:when test="${isEdit}">${appointment.code} &middot; Only scheduled appointments can be edited.</c:when>
                        <c:otherwise>Book for an already registered patient, or register a first-timer right here without leaving this form.</c:otherwise>
                    </c:choose>
                </p>
            </div>
        </div>
        <div class="card-body">
            <c:if test="${not isEdit}">
                <div class="booking-mode">
                    <span class="booking-mode-label" id="patientModeLabel">Patient type</span>
                    <div class="booking-mode-options" role="radiogroup" aria-labelledby="patientModeLabel">
                        <label class="mode-option ${newPatientMode ? '' : 'is-selected'}">
                            <input type="radio" name="patientMode" value="existing" ${newPatientMode ? '' : 'checked'}>
                            <span class="mode-option-body">
                                <span class="mode-option-title">Registered patient</span>
                                <span class="mode-option-sub">Pick a patient who already has a profile and patient code.</span>
                            </span>
                        </label>
                        <label class="mode-option ${newPatientMode ? 'is-selected' : ''}">
                            <input type="radio" name="patientMode" value="new" ${newPatientMode ? 'checked' : ''}>
                            <span class="mode-option-body">
                                <span class="mode-option-title">First-time patient</span>
                                <span class="mode-option-sub">No prior registration needed &mdash; enter the details below while booking.</span>
                            </span>
                        </label>
                    </div>
                </div>

                <div class="new-patient-panel" data-new-patient ${newPatientMode ? '' : 'hidden'}>
                    <div class="new-patient-head">
                        <span class="new-patient-title">New patient details</span>
                        <span class="new-patient-note">A patient code and medical record are created automatically once the appointment is booked.</span>
                    </div>
                    <div class="form-grid">
                        <div class="field">
                            <label for="firstName">First name</label>
                            <input type="text" id="firstName" name="firstName" required maxlength="60"
                                   placeholder="e.g. Aarav" value="<c:out value='${param.firstName}'/>" ${newPatientMode ? '' : 'disabled'}>
                        </div>
                        <div class="field">
                            <label for="lastName">Last name</label>
                            <input type="text" id="lastName" name="lastName" required maxlength="60"
                                   placeholder="e.g. Sharma" value="<c:out value='${param.lastName}'/>" ${newPatientMode ? '' : 'disabled'}>
                        </div>
                        <div class="field">
                            <label for="gender">Gender</label>
                            <select id="gender" name="gender" required ${newPatientMode ? '' : 'disabled'}>
                                <option value="">Select gender</option>
                                <option value="Male" ${param.gender == 'Male' ? 'selected' : ''}>Male</option>
                                <option value="Female" ${param.gender == 'Female' ? 'selected' : ''}>Female</option>
                                <option value="Other" ${param.gender == 'Other' ? 'selected' : ''}>Other</option>
                            </select>
                        </div>
                        <div class="field">
                            <label for="dateOfBirth">Date of birth</label>
                            <input type="date" id="dateOfBirth" name="dateOfBirth" required
                                   value="<c:out value='${param.dateOfBirth}'/>" ${newPatientMode ? '' : 'disabled'}>
                        </div>
                        <div class="field">
                            <label for="phone">Phone number</label>
                            <input type="tel" id="phone" name="phone" required maxlength="15"
                                   pattern="[0-9+\- ]{7,15}" title="7 to 15 digits; spaces, + and - are allowed"
                                   placeholder="e.g. 98765 43210" value="<c:out value='${param.phone}'/>" ${newPatientMode ? '' : 'disabled'}>
                        </div>
                        <div class="field">
                            <label for="bloodGroup">Blood group <span class="optional">(optional)</span></label>
                            <select id="bloodGroup" name="bloodGroup" ${newPatientMode ? '' : 'disabled'}>
                                <option value="">Not known</option>
                                <c:forEach var="bg" items="${['A+','A-','B+','B-','AB+','AB-','O+','O-']}">
                                    <option value="${bg}" ${param.bloodGroup == bg ? 'selected' : ''}>${bg}</option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="field full">
                            <label for="email">Email address <span class="optional">(optional)</span></label>
                            <input type="email" id="email" name="email" maxlength="100"
                                   placeholder="patient@example.com" value="<c:out value='${param.email}'/>" ${newPatientMode ? '' : 'disabled'}>
                        </div>
                        <div class="field full">
                            <label for="address">Residential address <span class="optional">(optional)</span></label>
                            <textarea id="address" name="address" maxlength="255"
                                      placeholder="House, street, area, city, PIN code" ${newPatientMode ? '' : 'disabled'}><c:out value="${param.address}"/></textarea>
                        </div>
                        <div class="field">
                            <label for="emergencyContactName">Emergency contact name <span class="optional">(optional)</span></label>
                            <input type="text" id="emergencyContactName" name="emergencyContactName" maxlength="100"
                                   placeholder="e.g. Sunita Sharma" value="<c:out value='${param.emergencyContactName}'/>" ${newPatientMode ? '' : 'disabled'}>
                        </div>
                        <div class="field">
                            <label for="emergencyContactPhone">Emergency contact phone <span class="optional">(optional)</span></label>
                            <input type="tel" id="emergencyContactPhone" name="emergencyContactPhone" maxlength="15"
                                   pattern="[0-9+\- ]{7,15}" title="7 to 15 digits; spaces, + and - are allowed"
                                   placeholder="e.g. 98765 43211" value="<c:out value='${param.emergencyContactPhone}'/>" ${newPatientMode ? '' : 'disabled'}>
                        </div>
                        <div class="field">
                            <label for="allergies">Known allergies <span class="optional">(optional)</span></label>
                            <input type="text" id="allergies" name="allergies" maxlength="500"
                                   placeholder="e.g. Penicillin, dust mites" value="<c:out value='${param.allergies}'/>" ${newPatientMode ? '' : 'disabled'}>
                        </div>
                        <div class="field">
                            <label for="chronicConditions">Chronic conditions <span class="optional">(optional)</span></label>
                            <input type="text" id="chronicConditions" name="chronicConditions" maxlength="500"
                                   placeholder="e.g. Hypertension, diabetes" value="<c:out value='${param.chronicConditions}'/>" ${newPatientMode ? '' : 'disabled'}>
                        </div>
                    </div>
                </div>
            </c:if>

            <div class="form-grid">
                <div class="field existing-patient-field" data-existing-patient ${newPatientMode ? 'hidden' : ''}>
                    <label for="patientId">${isEdit ? 'Patient' : 'Registered patient'}</label>
                    <select id="patientId" name="patientId" required ${newPatientMode ? 'disabled' : ''}>
                        <option value="">Select patient</option>
                        <c:forEach var="p" items="${patients}">
                            <option value="${p.id}"
                                ${(not empty appointment && not empty appointment.patient && appointment.patient.id == p.id) or ((empty appointment or empty appointment.patient) && not empty param.patientId && param.patientId == p.id) ? 'selected' : ''}>
                                <c:out value="${p.fullName}"/> (${p.patientCode})<c:if test="${not p.active}"> &ndash; inactive</c:if>
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="field">
                    <label for="doctorId">Doctor</label>
                    <select id="doctorId" name="doctorId" required>
                        <option value="">Select doctor</option>
                        <c:forEach var="d" items="${doctors}">
                            <option value="${d.id}"
                                ${(not empty appointment && not empty appointment.doctor && appointment.doctor.id == d.id) or ((empty appointment or empty appointment.doctor) && not empty param.doctorId && param.doctorId == d.id) ? 'selected' : ''}>
                                <c:out value="${d.fullName}"/> &ndash; <c:out value="${d.department.name}"/><c:if test="${d.status != 'ACTIVE'}"> (on leave)</c:if>
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="field">
                    <label for="appointmentDate">Appointment date</label>
                    <input type="date" id="appointmentDate" name="appointmentDate" required
                           value="${not empty appointment && not empty appointment.appointmentDate ? appointment.appointmentDate : param.appointmentDate}">
                </div>
                <div class="field">
                    <label for="appointmentTime">Appointment time</label>
                    <input type="time" id="appointmentTime" name="appointmentTime" required
                           value="${not empty appointment && not empty appointment.appointmentTime ? appointment.appointmentTime : param.appointmentTime}">
                </div>
                <div class="field full">
                    <label for="reason">Reason for visit</label>
                    <input type="text" id="reason" name="reason" maxlength="255"
                           placeholder="e.g. Follow-up for blood pressure review"
                           value="<c:out value='${not empty appointment.reason ? appointment.reason : param.reason}'/>">
                </div>
                <div class="field full">
                    <label for="notes">Notes for the doctor <span class="optional">(optional)</span></label>
                    <textarea id="notes" name="notes" placeholder="Symptoms, reports to carry, special requests"><c:out value="${not empty appointment.notes ? appointment.notes : param.notes}"/></textarea>
                </div>
            </div>
            <p class="hint">
                <c:choose>
                    <c:when test="${isEdit}">If the chosen doctor is on leave or outside their consulting hours, the booking will be rejected with a clear message.</c:when>
                    <c:otherwise>A first-time patient is registered with a medical record before the booking is saved. If the booking is rejected, the new patient record is rolled back as well.</c:otherwise>
                </c:choose>
            </p>
        </div>
    </section>

    <div class="form-actions">
        <button class="btn btn-primary" type="submit">${isEdit ? 'Save changes' : 'Book appointment'}</button>
        <a class="btn btn-ghost" href="${ctx}/appointments">Cancel</a>
    </div>
</form>

<%@ include file="common/footer.jsp" %>
