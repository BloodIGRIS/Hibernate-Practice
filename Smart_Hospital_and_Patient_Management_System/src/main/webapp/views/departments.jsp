<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="isEdit" value="${not empty editDepartment && not empty editDepartment.id}" />
<c:set var="pageTitle" value="Departments" />
<c:set var="pageSubtitle" value="Clinical departments and the specializations practised in them" />
<c:set var="activeMenu" value="departments" />
<c:set var="useValidation" value="true" />

<%@ include file="common/header.jsp" %>

<div class="dept-layout">
    <section class="card form-card form-aside">
        <div class="card-head">
            <div>
                <h2 class="card-title">${isEdit ? 'Edit department' : 'Add department'}</h2>
                <p class="card-sub">${isEdit ? 'Update the details of this department.' : 'Create a new clinical department.'}</p>
            </div>
        </div>
        <div class="card-body">
            <form class="form" method="post" action="${ctx}/departments" data-validate data-submit-once>
                <input type="hidden" name="action" value="save">
                <c:if test="${isEdit}">
                    <input type="hidden" name="id" value="${editDepartment.id}">
                </c:if>
                <div class="form-grid form-grid-1">
                    <div class="field">
                        <label for="code">Department code</label>
                        <input type="text" id="code" name="code" required maxlength="10" placeholder="e.g. CARD"
                               value="<c:out value='${editDepartment.code}'/>" class="code-upper">
                        <span class="hint">Short unique code, shown on doctor profiles.</span>
                    </div>
                    <div class="field">
                        <label for="name">Department name</label>
                        <input type="text" id="name" name="name" required maxlength="100"
                               placeholder="e.g. Cardiology" value="<c:out value='${editDepartment.name}'/>">
                    </div>
                    <div class="field">
                        <label for="location">Location <span class="optional">(optional)</span></label>
                        <input type="text" id="location" name="location" maxlength="120"
                               placeholder="e.g. Block A, 2nd floor" value="<c:out value='${editDepartment.location}'/>">
                    </div>
                    <div class="field">
                        <label for="phone">Extension / phone <span class="optional">(optional)</span></label>
                        <input type="tel" id="phone" name="phone" maxlength="15" pattern="[0-9+\- ]{7,15}"
                               title="7 to 15 digits; spaces, + and - are allowed"
                               placeholder="e.g. 022 4000 1200" value="<c:out value='${editDepartment.phone}'/>">
                    </div>
                    <div class="field">
                        <label for="description">Description <span class="optional">(optional)</span></label>
                        <textarea id="description" name="description" maxlength="500"
                                  placeholder="What the department handles"><c:out value="${editDepartment.description}"/></textarea>
                    </div>
                </div>
                <div class="form-actions form-actions-left">
                    <button class="btn btn-primary" type="submit">${isEdit ? 'Save changes' : 'Add department'}</button>
                    <c:if test="${isEdit}">
                        <a class="btn btn-ghost" href="${ctx}/departments">Cancel</a>
                    </c:if>
                </div>
            </form>
        </div>
    </section>

    <div class="dept-main">
        <section class="card">
            <div class="card-head">
                <div>
                    <h2 class="card-title">Departments</h2>
                    <p class="card-sub">Departments registered: <c:out value="${fn:length(departments)}"/></p>
                </div>
            </div>
            <c:choose>
                <c:when test="${empty departments}">
                    <div class="empty-state">
                        <p>No departments have been created yet. Use the form to add the first one.</p>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="table-wrap">
                        <table class="table">
                            <thead>
                            <tr>
                                <th>Department</th>
                                <th>Location</th>
                                <th>Phone</th>
                                <th>Doctors</th>
                                <th class="actions-cell">Actions</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="d" items="${departments}">
                                <tr>
                                    <td>
                                        <div class="dept-name">
                                            <span class="mono badge badge-gray"><c:out value="${d.code}"/></span>
                                            <strong><c:out value="${d.name}"/></strong>
                                        </div>
                                        <c:if test="${not empty d.description}">
                                            <div class="person-sub"><c:out value="${d.description}"/></div>
                                        </c:if>
                                    </td>
                                    <td><c:out value="${empty d.location ? '-' : d.location}"/></td>
                                    <td><c:out value="${empty d.phone ? '-' : d.phone}"/></td>
                                    <td>
                                        <span class="badge ${d.doctorCount > 0 ? 'badge-teal' : 'badge-gray'}">Doctors &middot; ${d.doctorCount}</span>
                                        <c:if test="${not empty d.doctors}">
                                            <div class="person-sub">
                                                <c:forEach var="doc" items="${d.doctors}" varStatus="s"><c:if test="${!s.first}">, </c:if><c:out value="${doc.fullName}"/></c:forEach>
                                            </div>
                                        </c:if>
                                    </td>
                                    <td class="actions-cell">
                                        <div class="row-actions">
                                            <a class="btn btn-ghost btn-sm" href="${ctx}/departments?edit=${d.id}">Edit</a>
                                            <form class="inline-form" method="post" action="${ctx}/departments"
                                                  data-confirm="Delete department ${d.name}? Departments with doctors cannot be deleted.">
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

        <section class="card">
            <div class="card-head">
                <div>
                    <h2 class="card-title">Specializations</h2>
                    <p class="card-sub">Specializations: ${fn:length(specializations)} &middot; practised across the medical team</p>
                </div>
                <a class="card-link" href="${ctx}/doctors">View doctors</a>
            </div>
            <div class="card-body">
                <c:choose>
                    <c:when test="${empty specializations}">
                        <p class="muted">No specializations are configured.</p>
                    </c:when>
                    <c:otherwise>
                        <div class="spec-grid">
                            <c:forEach var="s" items="${specializations}">
                                <div class="spec-card">
                                    <div>
                                        <strong><c:out value="${s.name}"/></strong>
                                        <c:if test="${not empty s.description}">
                                            <p class="person-sub"><c:out value="${s.description}"/></p>
                                        </c:if>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </section>
    </div>
</div>

<%@ include file="common/footer.jsp" %>
