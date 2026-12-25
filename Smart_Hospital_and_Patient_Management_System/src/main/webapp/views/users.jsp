<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="isEdit" value="${not empty editUser && not empty editUser.id}" />
<c:set var="pageTitle" value="User accounts" />
<c:set var="pageSubtitle" value="Staff logins and role-based access to the portal" />
<c:set var="activeMenu" value="users" />
<c:set var="useValidation" value="true" />

<%@ include file="common/header.jsp" %>

<div class="dept-layout">
    <section class="card form-card form-aside">
        <div class="card-head">
            <div>
                <h2 class="card-title">${isEdit ? 'Edit user account' : 'Create user account'}</h2>
                <p class="card-sub">${isEdit ? 'Leave the password blank to keep the current one.' : 'The new user can sign in immediately.'}</p>
            </div>
        </div>
        <div class="card-body">
            <form class="form" method="post" action="${ctx}/users" data-password-form data-submit-once>
                <input type="hidden" name="action" value="${isEdit ? 'update' : 'create'}">
                <c:if test="${isEdit}">
                    <input type="hidden" name="id" value="${editUser.id}">
                </c:if>
                <div class="form-grid form-grid-1">
                    <div class="field">
                        <label for="fullName">Full name</label>
                        <input type="text" id="fullName" name="fullName" required maxlength="100" minlength="3"
                               placeholder="e.g. Priya Nair" value="<c:out value='${editUser.fullName}'/>">
                    </div>
                    <div class="field">
                        <label for="username">Username</label>
                        <input type="text" id="username" name="username" required maxlength="40" autocomplete="off"
                               placeholder="e.g. priya.nair" value="<c:out value='${editUser.username}'/>">
                    </div>
                    <div class="field">
                        <label for="email">Email address <span class="optional">(optional)</span></label>
                        <input type="email" id="email" name="email" maxlength="100"
                               placeholder="priya@hospital.org" value="<c:out value='${editUser.email}'/>">
                    </div>
                    <div class="field">
                        <label for="role">Role</label>
                        <select id="role" name="role" required>
                            <option value="RECEPTIONIST" ${empty editUser || editUser.role == 'RECEPTIONIST' ? 'selected' : ''}>Receptionist &ndash; front desk &amp; billing</option>
                            <option value="DOCTOR" ${editUser.role == 'DOCTOR' ? 'selected' : ''}>Doctor &ndash; clinical access</option>
                            <option value="ADMIN" ${editUser.role == 'ADMIN' ? 'selected' : ''}>Administrator &ndash; full access</option>
                        </select>
                    </div>
                    <div class="field">
                        <label for="password">${isEdit ? 'New password' : 'Password'}</label>
                        <div class="input-wrap">
                            <input type="password" id="password" name="password" minlength="6" maxlength="60"
                                   autocomplete="new-password" ${isEdit ? '' : 'required'}
                                   placeholder="${isEdit ? 'Leave blank to keep current password' : 'At least 6 characters'}">
                            <button class="input-toggle" type="button" data-toggle-password="#password" aria-label="Show or hide password">Show</button>
                        </div>
                        <span class="field-error" aria-live="polite"></span>
                    </div>
                    <c:if test="${not isEdit}">
                        <div class="field">
                            <label for="confirmPassword">Confirm password</label>
                            <div class="input-wrap">
                                <input type="password" id="confirmPassword" name="confirmPassword" minlength="6" maxlength="60"
                                       autocomplete="new-password" required data-match="#password"
                                       placeholder="Re-enter the password">
                                <button class="input-toggle" type="button" data-toggle-password="#confirmPassword" aria-label="Show or hide password">Show</button>
                            </div>
                            <span class="field-error" aria-live="polite"></span>
                        </div>
                    </c:if>
                    <div class="field">
                        <label class="checkbox-label">
                            <input type="checkbox" name="active" value="true" ${empty editUser || editUser.active ? 'checked' : ''}>
                            <span>Account is active (inactive users cannot sign in)</span>
                        </label>
                    </div>
                </div>
                <div class="form-actions form-actions-left">
                    <button class="btn btn-primary" type="submit">${isEdit ? 'Save changes' : 'Create account'}</button>
                    <c:if test="${isEdit}">
                        <a class="btn btn-ghost" href="${ctx}/users">Cancel</a>
                    </c:if>
                </div>
            </form>
        </div>
    </section>

    <div class="dept-main">
        <section class="card">
            <div class="card-head">
                <div>
                    <h2 class="card-title">Staff accounts</h2>
                    <p class="card-sub">Accounts: <c:out value="${fn:length(users)}"/></p>
                </div>
            </div>
            <div class="table-wrap">
                <table class="table">
                    <thead>
                    <tr>
                        <th>User</th>
                        <th>Email</th>
                        <th>Role</th>
                        <th>Status</th>
                        <th class="actions-cell">Actions</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="u" items="${users}">
                        <tr>
                            <td>
                                <div class="person">
                                    <span class="avatar-sm">${u.initials}</span>
                                    <div>
                                        <div class="person-name">
                                            <c:out value="${u.fullName}"/>
                                            <c:if test="${u.id == sessionScope.loggedInUser.id}"><span class="badge badge-gray">You</span></c:if>
                                        </div>
                                        <div class="person-sub">@${u.username}</div>
                                    </div>
                                </div>
                            </td>
                            <td><c:out value="${empty u.email ? '-' : u.email}"/></td>
                            <td>
                                <span class="badge ${u.role == 'ADMIN' ? 'badge-teal' : (u.role == 'DOCTOR' ? 'badge-blue' : 'badge-amber')}">${u.roleLabel}</span>
                            </td>
                            <td>
                                <span class="badge ${u.active ? 'badge-green' : 'badge-gray'}">${u.active ? 'Active' : 'Disabled'}</span>
                            </td>
                            <td class="actions-cell">
                                <div class="row-actions">
                                    <a class="btn btn-ghost btn-sm" href="${ctx}/users?edit=${u.id}">Edit</a>
                                    <c:if test="${u.id != sessionScope.loggedInUser.id}">
                                        <form class="inline-form" method="post" action="${ctx}/users"
                                              data-confirm="Delete user account @${u.username}? This cannot be undone.">
                                            <input type="hidden" name="action" value="delete">
                                            <input type="hidden" name="id" value="${u.id}">
                                            <button class="btn btn-danger btn-sm" type="submit">Delete</button>
                                        </form>
                                    </c:if>
                                </div>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </section>
    </div>
</div>

<%@ include file="common/footer.jsp" %>
