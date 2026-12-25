<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <meta name="description" content="Sign in to OneVistaCare (OVC) &mdash; One Platform. Complete Care.">
    <meta name="theme-color" content="#0e3128">
    <title>Sign in &middot; OneVistaCare</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/images/favicon.svg">
    <link rel="stylesheet" href="${ctx}/css/base.css">
    <link rel="stylesheet" href="${ctx}/css/layout.css">
    <link rel="stylesheet" href="${ctx}/css/components.css">
    <link rel="stylesheet" href="${ctx}/css/forms.css">
    <link rel="stylesheet" href="${ctx}/css/login.css">
    <link rel="stylesheet" href="${ctx}/css/responsive.css">
    <link rel="stylesheet" href="${ctx}/css/print.css" media="print">
</head>
<body class="auth-body">
<div class="auth-shell">
    <section class="auth-intro" aria-label="OneVistaCare">
        <div class="auth-brand">
            <span class="brand-mark" aria-hidden="true">
                <svg viewBox="0 0 24 24" width="22" height="22" fill="none">
                    <path d="M18.72 7.30A8.2 8.2 0 1 0 18.72 16.70" stroke="#14513F" stroke-width="2.3" stroke-linecap="round"/>
                    <path d="M8.4 12.2l2.5 2.4 4.7-4.8" stroke="#C63D2B" stroke-width="2.3" stroke-linecap="round" stroke-linejoin="round"/>
                </svg>
            </span>
            <span class="brand-text"><strong>OneVistaCare</strong><small>OVC &middot; Staff workspace</small></span>
        </div>

        <div class="auth-intro-body">
            <h1>One Platform. Complete Care.</h1>
            <p>From first registration to final payment, your hospital runs in one connected workspace.</p>
            <ul class="auth-caps" aria-label="What OneVistaCare covers">
                <li>Patients</li>
                <li>Appointments</li>
                <li>Prescriptions</li>
                <li>Billing</li>
            </ul>
        </div>

        <p class="auth-intro-foot">OVC &middot; Staff workspace</p>
    </section>

    <section class="auth-panel">
        <div class="auth-panel-head">
            <h2>Staff sign in</h2>
            <p>Enter your hospital account details to continue.</p>
        </div>

        <c:if test="${param.logout == '1'}">
            <div class="alert alert-info" role="status">
                <span class="alert-icon" aria-hidden="true">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><circle cx="12" cy="12" r="9.2"/><path d="M12 11v5.4"/><path d="M12 7.6v.1"/></svg>
                </span>
                <span class="alert-text">You have been signed out safely.</span>
            </div>
        </c:if>
        <%@ include file="views/common/messages.jsp" %>

        <form class="form" method="post" action="${ctx}/login" data-validate>
            <div class="field">
                <label for="username">Username</label>
                <input type="text" id="username" name="username" required autofocus autocomplete="username"
                       placeholder="e.g. admin" value="<c:out value='${username}'/>">
            </div>
            <div class="field">
                <label for="password">Password</label>
                <div class="input-wrap">
                    <input type="password" id="password" name="password" required autocomplete="current-password"
                           placeholder="Enter your password">
                    <button type="button" class="input-toggle" data-toggle-password="#password">Show</button>
                </div>
            </div>
            <button type="submit" class="btn btn-primary btn-block">Sign in</button>
        </form>

        <div class="demo-box">
            <p class="demo-title">Demo accounts</p>
            <div class="demo-row"><code>admin</code><span>Administrator</span><code>admin123</code></div>
            <div class="demo-row"><code>doctor</code><span>Doctor</span><code>doctor123</code></div>
            <div class="demo-row"><code>reception</code><span>Receptionist</span><code>reception123</code></div>
        </div>

        <p class="auth-switch">New staff member? <a href="${ctx}/register">Create an account</a></p>
    </section>
</div>
<p class="auth-copy">&copy; 2026 OneVistaCare (OVC) &middot; One Platform. Complete Care.</p>
<script src="${ctx}/js/script.js"></script>
<script src="${ctx}/js/validation.js"></script>
</body>
</html>
