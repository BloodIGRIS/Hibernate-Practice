<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Doctors" />
<c:set var="pageSubtitle" value="Consultants, their departments and specializations" />
<c:set var="activeMenu" value="doctors" />

<%@ include file="common/header.jsp" %>

<div class="toolbar">
    <form class="filters" method="get" action="${ctx}/doctors" role="search">
        <div class="field-inline field-grow">
            <label class="sr-only" for="keyword">Search doctors</label>
            <input type="search" id="keyword" name="keyword" value="<c:out value='${keyword}'/>"
                   placeholder="Search by name, code, qualification or phone">
        </div>
        <div class="field-inline">
            <label class="sr-only" for="departmentId">Department</label>
            <select id="departmentId" name="departmentId">
                <option value="">All departments</option>
                <c:forEach var="d" items="${departments}">
                    <option value="${d.id}" ${departmentId == d.id ? 'selected' : ''}><c:out value="${d.name}"/></option>
                </c:forEach>
            </select>
        </div>
        <div class="field-inline">
            <label class="sr-only" for="specializationId">Specialization</label>
            <select id="specializationId" name="specializationId">
                <option value="">All specializations</option>
                <c:forEach var="s" items="${specializations}">
                    <option value="${s.id}" ${specializationId == s.id ? 'selected' : ''}><c:out value="${s.name}"/></option>
                </c:forEach>
            </select>
        </div>
        <button class="btn btn-outline" type="submit">Filter</button>
        <c:if test="${not empty keyword or not empty departmentId or not empty specializationId}">
            <a class="btn btn-ghost" href="${ctx}/doctors">Clear</a>
        </c:if>
    </form>
    <a class="btn btn-primary" href="${ctx}/doctors?action=new">Add doctor</a>
</div>

<section class="card">
    <div class="card-head">
        <div>
            <h2 class="card-title">Medical team</h2>
            <p class="card-sub">Doctors found: <c:out value="${fn:length(doctors)}"/></p>
        </div>
    </div>

    <c:choose>
        <c:when test="${empty doctors}">
            <div class="empty-state">
                <p>No doctors match the selected filters.</p>
                <a class="btn btn-outline btn-sm" href="${ctx}/doctors">Show all doctors</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table class="table">
                    <thead>
                    <tr>
                        <th>Doctor</th>
                        <th>Department</th>
                        <th>Specializations</th>
                        <th>Availability</th>
                        <th class="num">Consultation fee</th>
                        <th>Status</th>
                        <th class="actions-cell">Actions</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="d" items="${doctors}">
                        <tr>
                            <td>
                                <div class="person">
                                    <span class="avatar-sm">${d.initials}</span>
                                    <div>
                                        <div class="person-name"><c:out value="${d.fullName}"/></div>
                                        <div class="person-sub">${d.doctorCode} &middot; <c:out value="${empty d.qualification ? 'Qualification not listed' : d.qualification}"/></div>
                                    </div>
                                </div>
                            </td>
                            <td>
                                <div><c:out value="${d.department.name}"/></div>
                                <div class="person-sub"><c:out value="${d.department.code}"/></div>
                            </td>
                            <td><span class="cell-text"><c:out value="${d.specializationNames}"/></span></td>
                            <td>
                                <div class="cell-text"><c:out value="${d.availabilityText}"/></div>
                                <c:if test="${not empty d.experienceYears}">
                                    <div class="person-sub">${d.experienceYears} yrs experience</div>
                                </c:if>
                            </td>
                            <td class="num">&#8377;<fmt:formatNumber value="${d.consultationFee}" pattern="#,##0.00" /></td>
                            <td>
                                <span class="badge ${d.status == 'ACTIVE' ? 'badge-green' : 'badge-amber'}">${d.statusLabel}</span>
                            </td>
                            <td class="actions-cell">
                                <div class="row-actions">
                                    <a class="btn btn-ghost btn-sm" href="${ctx}/doctors?action=edit&id=${d.id}">Edit</a>
                                    <form class="inline-form" method="post" action="${ctx}/doctors"
                                          data-confirm="<c:out value='Remove ${d.fullName}? Doctors with appointments cannot be removed.'/>">
                                        <input type="hidden" name="action" value="delete">
                                        <input type="hidden" name="id" value="${d.id}">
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
