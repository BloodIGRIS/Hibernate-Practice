<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="status" value="${requestScope['jakarta.servlet.error.status_code']}" />
<c:set var="signedIn" value="${not empty sessionScope.loggedInUser}" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <meta name="description" content="OneVistaCare (OVC) &mdash; One Platform. Complete Care.">
    <meta name="theme-color" content="#0e3128">
    <title>Something went wrong &middot; OneVistaCare</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/images/favicon.svg">
    <link rel="stylesheet" href="${ctx}/css/base.css">
    <link rel="stylesheet" href="${ctx}/css/layout.css">
    <link rel="stylesheet" href="${ctx}/css/components.css">
    <link rel="stylesheet" href="${ctx}/css/forms.css">
    <link rel="stylesheet" href="${ctx}/css/login.css">
    <link rel="stylesheet" href="${ctx}/css/responsive.css">
</head>
<body class="auth-body error-body">
<main class="error-card">
    <span class="brand-mark error-mark" aria-hidden="true">
        <svg viewBox="0 0 24 24" width="24" height="24" fill="none">
            <path d="M18.72 7.30A8.2 8.2 0 1 0 18.72 16.70" stroke="#14513F" stroke-width="2.3" stroke-linecap="round"/>
            <path d="M8.4 12.2l2.5 2.4 4.7-4.8" stroke="#C63D2B" stroke-width="2.3" stroke-linecap="round" stroke-linejoin="round"/>
        </svg>
    </span>
    <p class="error-brand">OneVistaCare</p>
    <div class="error-head">
        <p class="error-code">${empty status ? 'Error' : status}</p>
        <c:choose>
            <c:when test="${status == 404}">
                <h1>Page not found</h1>
            </c:when>
            <c:when test="${status == 403}">
                <h1>Access denied</h1>
            </c:when>
            <c:otherwise>
                <h1>Something went wrong</h1>
            </c:otherwise>
        </c:choose>
    </div>
    <c:choose>
        <c:when test="${status == 404}">
            <p>The page you are looking for has been moved or does not exist.</p>
        </c:when>
        <c:when test="${status == 403}">
            <p>Your account does not have permission to open this page.</p>
        </c:when>
        <c:otherwise>
            <p>An unexpected error stopped this page from loading. Please try again in a moment.</p>
        </c:otherwise>
    </c:choose>
    <div class="error-actions">
        <c:choose>
            <c:when test="${signedIn}">
                <a class="btn btn-primary" href="${ctx}/dashboard">Back to dashboard</a>
            </c:when>
            <c:otherwise>
                <a class="btn btn-primary" href="${ctx}/login">Go to sign in</a>
            </c:otherwise>
        </c:choose>
    </div>
</main>
<p class="auth-copy">&copy; 2026 OneVistaCare (OVC) &middot; One Platform. Complete Care.</p>
</body>
</html>
