<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="isEdit" value="${not empty doctor && not empty doctor.id}" />
<c:set var="pageTitle" value="${isEdit ? 'Edit doctor' : 'Add doctor'}" />
<c:set var="pageSubtitle" value="${isEdit ? 'Update profile, department and availability' : 'Add a consultant to the medical team'}" />
<c:set var="activeMenu" value="doctors" />
<c:set var="useValidation" value="true" />

<%@ include file="common/header.jsp" %>

<div class="toolbar">
    <a class="btn btn-ghost" href="${ctx}/doctors">&larr; Back to doctors</a>
</div>

<form class="form" method="post" action="${ctx}/doctors" data-validate data-submit-once>
    <input type="hidden" name="action" value="${isEdit ? 'update' : 'create'}">
    <c:if test="${isEdit}">
        <input type="hidden" name="id" value="${doctor.id}">
    </c:if>

    <section class="card form-card">
        <div class="card-head">
            <div>
                <h2 class="card-title">${isEdit ? 'Doctor profile' : 'Personal &amp; professional details'}</h2>
                <p class="card-sub">
                    <c:choose>
                        <c:when test="${isEdit}">${doctor.doctorCode} &middot; Update the details below.</c:when>
                        <c:otherwise>A doctor code is generated automatically when you save.</c:otherwise>
                    </c:choose>
                </p>
            </div>
        </div>
        <div class="card-body">
            <div class="form-grid">
                <div class="field">
                    <label for="firstName">First name</label>
                    <input type="text" id="firstName" name="firstName" required maxlength="60"
                           placeholder="e.g. Meera" value="<c:out value='${doctor.firstName}'/>">
                </div>
                <div class="field">
                    <label for="lastName">Last name</label>
                    <input type="text" id="lastName" name="lastName" required maxlength="60"
                           placeholder="e.g. Iyer" value="<c:out value='${doctor.lastName}'/>">
                </div>
                <div class="field">
                    <label for="gender">Gender</label>
                    <select id="gender" name="gender" required>
                        <option value="">Select gender</option>
                        <option value="Male" ${doctor.gender == 'Male' ? 'selected' : ''}>Male</option>
                        <option value="Female" ${doctor.gender == 'Female' ? 'selected' : ''}>Female</option>
                        <option value="Other" ${doctor.gender == 'Other' ? 'selected' : ''}>Other</option>
                    </select>
                </div>
                <div class="field">
                    <label for="phone">Phone number</label>
                    <input type="tel" id="phone" name="phone" required maxlength="15" pattern="[0-9+\- ]{7,15}"
                           title="7 to 15 digits; spaces, + and - are allowed"
                           placeholder="e.g. 98765 43210" value="<c:out value='${doctor.phone}'/>">
                </div>
                <div class="field">
                    <label for="email">Email address</label>
                    <input type="email" id="email" name="email" maxlength="100"
                           placeholder="doctor@hospital.org" value="<c:out value='${doctor.email}'/>">
                </div>
                <div class="field">
                    <label for="qualification">Qualification</label>
                    <input type="text" id="qualification" name="qualification" maxlength="120"
                           placeholder="e.g. MBBS, MD (Cardiology)" value="<c:out value='${doctor.qualification}'/>">
                </div>
                <div class="field">
                    <label for="departmentId">Department</label>
                    <select id="departmentId" name="departmentId" required>
                        <option value="">Select department</option>
                        <c:forEach var="d" items="${departments}">
                            <option value="${d.id}" ${not empty doctor.department && doctor.department.id == d.id ? 'selected' : ''}>
                                <c:out value="${d.name}"/>
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="field">
                    <label for="status">Employment status</label>
                    <select id="status" name="status">
                        <option value="ACTIVE" ${doctor.status == 'ON_LEAVE' ? '' : 'selected'}>Active &ndash; available for appointments</option>
                        <option value="ON_LEAVE" ${doctor.status == 'ON_LEAVE' ? 'selected' : ''}>On leave &ndash; not bookable</option>
                    </select>
                </div>
                <div class="field">
                    <label for="experienceYears">Experience <span class="optional">(years)</span></label>
                    <input type="number" id="experienceYears" name="experienceYears" min="0" max="70" step="1"
                           placeholder="e.g. 12" value="${doctor.experienceYears}">
                </div>
                <div class="field">
                    <label for="consultationFee">Consultation fee (&#8377;)</label>
                    <input type="number" id="consultationFee" name="consultationFee" min="0" max="100000" step="0.01"
                           placeholder="e.g. 600" value="${doctor.consultationFee}">
                </div>
                <div class="field full">
                    <label for="availableDays">Available days</label>
                    <input type="text" id="availableDays" name="availableDays" maxlength="100"
                           placeholder="e.g. Mon - Fri" value="<c:out value='${doctor.availableDays}'/>">
                </div>
                <div class="field">
                    <label for="availableFrom">Available from</label>
                    <input type="time" id="availableFrom" name="availableFrom" value="${doctor.availableFrom}">
                </div>
                <div class="field">
                    <label for="availableTo">Available until</label>
                    <input type="time" id="availableTo" name="availableTo" value="${doctor.availableTo}">
                </div>
            </div>
        </div>
    </section>

    <section class="card form-card">
        <div class="card-head">
            <div>
                <h2 class="card-title">Specializations</h2>
                <p class="card-sub">Select every area this doctor practises in.</p>
            </div>
        </div>
        <div class="card-body">
            <c:choose>
                <c:when test="${empty specializations}">
                    <p class="muted">No specializations have been set up yet.</p>
                </c:when>
                <c:otherwise>
                    <div class="check-grid">
                        <c:forEach var="s" items="${specializations}">
                            <label class="check-chip">
                                <input type="checkbox" name="specializationIds" value="${s.id}"
                                       ${selectedSpecIds.contains(s.id) ? 'checked' : ''}>
                                <span>
                                    <strong><c:out value="${s.name}"/></strong>
                                    <c:if test="${not empty s.description}">
                                        <small><c:out value="${s.description}"/></small>
                                    </c:if>
                                </span>
                            </label>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </section>

    <div class="form-actions">
        <button class="btn btn-primary" type="submit">${isEdit ? 'Save changes' : 'Add doctor'}</button>
        <a class="btn btn-ghost" href="${ctx}/doctors">Cancel</a>
    </div>
</form>

<%@ include file="common/footer.jsp" %>
