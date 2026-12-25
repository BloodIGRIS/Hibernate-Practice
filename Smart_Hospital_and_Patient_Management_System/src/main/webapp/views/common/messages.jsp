<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:if test="${not empty error}">
    <div class="alert alert-error" role="alert">
        <span class="alert-icon" aria-hidden="true">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><circle cx="12" cy="12" r="9.2"/><path d="M12 7.6v5.6"/><path d="M12 16.5v.1"/></svg>
        </span>
        <span class="alert-text"><c:out value="${error}"/></span>
        <button class="alert-close" type="button" data-dismiss aria-label="Dismiss">
            <svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" aria-hidden="true"><path d="M6 6l12 12M18 6L6 18"/></svg>
        </button>
    </div>
</c:if>
<c:if test="${not empty message}">
    <div class="alert alert-success" role="status">
        <span class="alert-icon" aria-hidden="true">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="9.2"/><path d="M8.2 12.4l2.6 2.6 5-5.4"/></svg>
        </span>
        <span class="alert-text"><c:out value="${message}"/></span>
        <button class="alert-close" type="button" data-dismiss aria-label="Dismiss">
            <svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" aria-hidden="true"><path d="M6 6l12 12M18 6L6 18"/></svg>
        </button>
    </div>
</c:if>
<c:if test="${not empty sessionScope.flashSuccess}">
    <div class="alert alert-success" role="status">
        <span class="alert-icon" aria-hidden="true">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="9.2"/><path d="M8.2 12.4l2.6 2.6 5-5.4"/></svg>
        </span>
        <span class="alert-text"><c:out value="${sessionScope.flashSuccess}"/></span>
        <button class="alert-close" type="button" data-dismiss aria-label="Dismiss">
            <svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" aria-hidden="true"><path d="M6 6l12 12M18 6L6 18"/></svg>
        </button>
    </div>
    <c:remove var="flashSuccess" scope="session" />
</c:if>
<c:if test="${not empty sessionScope.flashError}">
    <div class="alert alert-error" role="alert">
        <span class="alert-icon" aria-hidden="true">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><circle cx="12" cy="12" r="9.2"/><path d="M12 7.6v5.6"/><path d="M12 16.5v.1"/></svg>
        </span>
        <span class="alert-text"><c:out value="${sessionScope.flashError}"/></span>
        <button class="alert-close" type="button" data-dismiss aria-label="Dismiss">
            <svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" aria-hidden="true"><path d="M6 6l12 12M18 6L6 18"/></svg>
        </button>
    </div>
    <c:remove var="flashError" scope="session" />
</c:if>
