<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Patients" />
<c:set var="pageSubtitle" value="Register patients and open their hospital records" />
<c:set var="activeMenu" value="patients" />

<%@ include file="common/header.jsp" %>

<div class="toolbar">
    <form class="filters" method="get" action="${ctx}/patients" role="search">
        <div class="field-inline field-grow">
            <label class="sr-only" for="keyword">Search patients</label>
            <input type="search" id="keyword" name="keyword" value="<c:out value='${keyword}'/>"
                   placeholder="Search by name, patient code, phone or email">
        </div>
        <button class="btn btn-outline" type="submit">Search</button>
        <c:if test="${not empty keyword}">
            <a class="btn btn-ghost" href="${ctx}/patients">Clear</a>
        </c:if>
    </form>
    <a class="btn btn-primary" href="${ctx}/patients?action=new">Register patient</a>
</div>

<section class="card">
    <div class="card-head">
        <div>
            <h2 class="card-title">Patient list</h2>
            <p class="card-sub">Patients found: <c:out value="${fn:length(patients)}"/><c:if test="${not empty keyword}"> for &ldquo;<c:out value="${keyword}"/>&rdquo;</c:if></p>
        </div>
    </div>

    <c:choose>
        <c:when test="${empty patients}">
            <div class="empty-state">
                <p>No patients match your search.</p>
                <a class="btn btn-outline btn-sm" href="${ctx}/patients">Show all patients</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table class="table">
                    <thead>
                    <tr>
                        <th>Patient</th>
                        <th>Gender &amp; age</th>
                        <th>Contact</th>
                        <th>Blood group</th>
                        <th>Registered</th>
                        <th>Status</th>
                        <th class="actions-cell">Actions</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="p" items="${patients}">
                        <tr>
                            <td>
                                <div class="person">
                                    <span class="avatar-sm">${p.initials}</span>
                                    <div>
                                        <div class="person-name"><c:out value="${p.fullName}"/></div>
                                        <div class="person-sub">${p.patientCode}</div>
                                    </div>
                                </div>
                            </td>
                            <td>
                                <div><c:out value="${p.gender}"/></div>
                                <div class="person-sub">${p.age} yrs &middot; ${p.dateOfBirthText}</div>
                            </td>
                            <td>
                                <div>${p.phone}</div>
                                <div class="person-sub"><c:out value="${empty p.email ? '-' : p.email}"/></div>
                            </td>
                            <td>
                                <span class="badge badge-gray"><c:out value="${empty p.bloodGroup ? 'Unknown' : p.bloodGroup}"/></span>
                            </td>
                            <td class="muted">${p.registeredAt.toLocalDate()}</td>
                            <td>
                                <span class="badge ${p.active ? 'badge-green' : 'badge-gray'}">${p.active ? 'Active' : 'Inactive'}</span>
                            </td>
                            <td class="actions-cell">
                                <div class="row-actions">
                                    <a class="btn btn-outline btn-sm" href="${ctx}/patients?action=view&id=${p.id}">View</a>
                                    <a class="btn btn-ghost btn-sm" href="${ctx}/patients?action=edit&id=${p.id}">Edit</a>
                                    <form class="inline-form" method="post" action="${ctx}/patients"
                                          data-confirm="<c:out value='Delete patient ${p.fullName}? This cannot be undone.'/>">
                                        <input type="hidden" name="action" value="delete">
                                        <input type="hidden" name="id" value="${p.id}">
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
