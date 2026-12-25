<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Edit patient" />
<c:set var="pageSubtitle" value="Update the patient profile" />
<c:set var="activeMenu" value="patients" />
<c:set var="useValidation" value="true" />

<%@ include file="common/header.jsp" %>

<div class="toolbar">
    <a class="btn btn-ghost" href="${ctx}/patients?action=view&id=${patient.id}">&larr; Back to patient</a>
</div>

<form class="form" method="post" action="${ctx}/patients" data-validate data-submit-once>
    <input type="hidden" name="action" value="update">
    <input type="hidden" name="id" value="${patient.id}">

    <section class="card form-card">
        <div class="card-head">
            <div>
                <h2 class="card-title"><c:out value="${patient.fullName}"/></h2>
                <p class="card-sub">${patient.patientCode} &middot; Registered ${patient.registeredAt.toLocalDate()}</p>
            </div>
            <span class="badge ${patient.active ? 'badge-green' : 'badge-gray'}">${patient.active ? 'Active' : 'Inactive'}</span>
        </div>
        <div class="card-body">
            <div class="form-grid">
                <div class="field">
                    <label for="firstName">First name</label>
                    <input type="text" id="firstName" name="firstName" required maxlength="60"
                           value="<c:out value='${patient.firstName}'/>">
                </div>
                <div class="field">
                    <label for="lastName">Last name</label>
                    <input type="text" id="lastName" name="lastName" required maxlength="60"
                           value="<c:out value='${patient.lastName}'/>">
                </div>
                <div class="field">
                    <label for="gender">Gender</label>
                    <select id="gender" name="gender" required>
                        <option value="Male" ${patient.gender == 'Male' ? 'selected' : ''}>Male</option>
                        <option value="Female" ${patient.gender == 'Female' ? 'selected' : ''}>Female</option>
                        <option value="Other" ${patient.gender == 'Other' ? 'selected' : ''}>Other</option>
                    </select>
                </div>
                <div class="field">
                    <label for="dateOfBirth">Date of birth</label>
                    <input type="date" id="dateOfBirth" name="dateOfBirth" required value="${patient.dateOfBirth}">
                </div>
                <div class="field">
                    <label for="bloodGroup">Blood group</label>
                    <select id="bloodGroup" name="bloodGroup">
                        <option value="">Not known</option>
                        <c:forEach var="bg" items="${['A+','A-','B+','B-','AB+','AB-','O+','O-']}">
                            <option value="${bg}" ${patient.bloodGroup == bg ? 'selected' : ''}>${bg}</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="field">
                    <label for="phone">Phone number</label>
                    <input type="tel" id="phone" name="phone" required maxlength="15" pattern="[0-9+\- ]{7,15}"
                           title="7 to 15 digits; spaces, + and - are allowed"
                           value="<c:out value='${patient.phone}'/>">
                </div>
                <div class="field full">
                    <label for="email">Email address</label>
                    <input type="email" id="email" name="email" maxlength="100"
                           value="<c:out value='${patient.email}'/>">
                </div>
                <div class="field full">
                    <label for="address">Residential address</label>
                    <textarea id="address" name="address" maxlength="255"><c:out value="${patient.address}"/></textarea>
                </div>
            </div>
        </div>
    </section>

    <section class="card form-card">
        <div class="card-head">
            <div>
                <h2 class="card-title">Emergency contact</h2>
                <p class="card-sub">Someone we can reach if the patient is unavailable.</p>
            </div>
        </div>
        <div class="card-body">
            <div class="form-grid">
                <div class="field">
                    <label for="emergencyContactName">Contact name</label>
                    <input type="text" id="emergencyContactName" name="emergencyContactName" maxlength="100"
                           value="<c:out value='${patient.emergencyContactName}'/>">
                </div>
                <div class="field">
                    <label for="emergencyContactPhone">Contact phone</label>
                    <input type="tel" id="emergencyContactPhone" name="emergencyContactPhone" maxlength="15"
                           pattern="[0-9+\- ]{7,15}" title="7 to 15 digits; spaces, + and - are allowed"
                           value="<c:out value='${patient.emergencyContactPhone}'/>">
                </div>
                <div class="field full">
                    <label class="checkbox-label">
                        <input type="checkbox" name="active" value="true" ${patient.active ? 'checked' : ''}>
                        <span>Patient is active (inactive patients cannot be booked for new appointments)</span>
                    </label>
                </div>
            </div>
        </div>
    </section>

    <div class="form-actions">
        <button class="btn btn-primary" type="submit">Save changes</button>
        <a class="btn btn-ghost" href="${ctx}/patients?action=view&id=${patient.id}">Cancel</a>
    </div>
</form>

<%@ include file="common/footer.jsp" %>
