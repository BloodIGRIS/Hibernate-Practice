<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Register patient" />
<c:set var="pageSubtitle" value="Create a patient profile with an initial medical record" />
<c:set var="activeMenu" value="patients" />
<c:set var="useValidation" value="true" />

<%@ include file="common/header.jsp" %>

<div class="toolbar">
    <a class="btn btn-ghost" href="${ctx}/patients">&larr; Back to patients</a>
</div>

<form class="form" method="post" action="${ctx}/patients" data-validate data-submit-once>
    <input type="hidden" name="action" value="create">

    <section class="card form-card">
        <div class="card-head">
            <div>
                <h2 class="card-title">Personal details</h2>
                <p class="card-sub">A patient code is generated automatically when you save.</p>
            </div>
        </div>
        <div class="card-body">
            <div class="form-grid">
                <div class="field">
                    <label for="firstName">First name</label>
                    <input type="text" id="firstName" name="firstName" required maxlength="60"
                           placeholder="e.g. Aarav" value="<c:out value='${param.firstName}'/>">
                </div>
                <div class="field">
                    <label for="lastName">Last name</label>
                    <input type="text" id="lastName" name="lastName" required maxlength="60"
                           placeholder="e.g. Sharma" value="<c:out value='${param.lastName}'/>">
                </div>
                <div class="field">
                    <label for="gender">Gender</label>
                    <select id="gender" name="gender" required>
                        <option value="">Select gender</option>
                        <option value="Male" ${param.gender == 'Male' ? 'selected' : ''}>Male</option>
                        <option value="Female" ${param.gender == 'Female' ? 'selected' : ''}>Female</option>
                        <option value="Other" ${param.gender == 'Other' ? 'selected' : ''}>Other</option>
                    </select>
                </div>
                <div class="field">
                    <label for="dateOfBirth">Date of birth</label>
                    <input type="date" id="dateOfBirth" name="dateOfBirth" required
                           value="<c:out value='${param.dateOfBirth}'/>">
                </div>
                <div class="field">
                    <label for="bloodGroup">Blood group</label>
                    <select id="bloodGroup" name="bloodGroup">
                        <option value="">Not known</option>
                        <c:forEach var="bg" items="${['A+','A-','B+','B-','AB+','AB-','O+','O-']}">
                            <option value="${bg}" ${param.bloodGroup == bg ? 'selected' : ''}>${bg}</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="field">
                    <label for="phone">Phone number</label>
                    <input type="tel" id="phone" name="phone" required maxlength="15" pattern="[0-9+\- ]{7,15}"
                           title="7 to 15 digits; spaces, + and - are allowed"
                           placeholder="e.g. 98765 43210" value="<c:out value='${param.phone}'/>">
                </div>
                <div class="field full">
                    <label for="email">Email address</label>
                    <input type="email" id="email" name="email" maxlength="100"
                           placeholder="patient@example.com" value="<c:out value='${param.email}'/>">
                </div>
                <div class="field full">
                    <label for="address">Residential address</label>
                    <textarea id="address" name="address" maxlength="255"
                              placeholder="House, street, area, city, PIN code"><c:out value="${param.address}"/></textarea>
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
                           placeholder="e.g. Sunita Sharma" value="<c:out value='${param.emergencyContactName}'/>">
                </div>
                <div class="field">
                    <label for="emergencyContactPhone">Contact phone</label>
                    <input type="tel" id="emergencyContactPhone" name="emergencyContactPhone" maxlength="15"
                           pattern="[0-9+\- ]{7,15}" title="7 to 15 digits; spaces, + and - are allowed"
                           placeholder="e.g. 98765 43211" value="<c:out value='${param.emergencyContactPhone}'/>">
                </div>
            </div>
        </div>
    </section>

    <section class="card form-card">
        <div class="card-head">
            <div>
                <h2 class="card-title">Medical record <span class="optional">(optional now, can be added later)</span></h2>
                <p class="card-sub">Saved as a medical record linked to this patient.</p>
            </div>
        </div>
        <div class="card-body">
            <div class="form-grid">
                <div class="field">
                    <label for="allergies">Known allergies</label>
                    <input type="text" id="allergies" name="allergies" maxlength="500"
                           placeholder="e.g. Penicillin, dust mites" value="<c:out value='${param.allergies}'/>">
                </div>
                <div class="field">
                    <label for="chronicConditions">Chronic conditions</label>
                    <input type="text" id="chronicConditions" name="chronicConditions" maxlength="500"
                           placeholder="e.g. Hypertension, diabetes" value="<c:out value='${param.chronicConditions}'/>">
                </div>
                <div class="field full">
                    <label for="medicalHistory">Past medical history</label>
                    <textarea id="medicalHistory" name="medicalHistory"
                              placeholder="Surgeries, hospitalisations, long-term medicines"><c:out value="${param.medicalHistory}"/></textarea>
                </div>
                <div class="field full">
                    <label for="familyHistory">Family history</label>
                    <textarea id="familyHistory" name="familyHistory"
                              placeholder="Relevant conditions among close family members"><c:out value="${param.familyHistory}"/></textarea>
                </div>
                <div class="field full">
                    <label for="notes">Additional notes</label>
                    <textarea id="notes" name="notes" placeholder="Anything else the care team should know"><c:out value="${param.notes}"/></textarea>
                </div>
            </div>
        </div>
    </section>

    <div class="form-actions">
        <button class="btn btn-primary" type="submit">Register patient</button>
        <a class="btn btn-ghost" href="${ctx}/patients">Cancel</a>
    </div>
</form>

<%@ include file="common/footer.jsp" %>
