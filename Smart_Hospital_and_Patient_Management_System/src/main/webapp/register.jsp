<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <meta name="description" content="Create your OneVistaCare (OVC) staff account &mdash; One Platform. Complete Care.">
    <meta name="theme-color" content="#0e3128">
    <title>Create account &middot; OneVistaCare</title>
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
            <h2>Create your account</h2>
            <p>New accounts start with receptionist access.</p>
        </div>

        <%@ include file="views/common/messages.jsp" %>

        <form class="form" method="post" action="${ctx}/register" data-validate data-password-form>
            <div class="field">
                <label for="fullName">Full name</label>
                <input type="text" id="fullName" name="fullName" required minlength="3" maxlength="100"
                       autocomplete="name" placeholder="e.g. Priya Sharma" value="<c:out value='${fullName}'/>">
            </div>
            <div class="form-grid">
                <div class="field">
                    <label for="username">Username</label>
                    <input type="text" id="username" name="username" required minlength="3" maxlength="30"
                           pattern="[A-Za-z0-9_.]{3,30}" autocomplete="username" placeholder="e.g. priya.sharma"
                           title="3-30 characters: letters, numbers, dot or underscore"
                           value="<c:out value='${username}'/>">
                </div>
                <div class="field">
                    <label for="email">Email <span class="optional">(optional)</span></label>
                    <input type="email" id="email" name="email" maxlength="100" autocomplete="email"
                           placeholder="name@hospital.org" value="<c:out value='${email}'/>">
                </div>
            </div>
            <div class="form-grid">
                <div class="field">
                    <label for="password">Password</label>
                    <div class="input-wrap">
                        <input type="password" id="password" name="password" required minlength="6"
                               autocomplete="new-password" placeholder="At least 6 characters">
                        <button type="button" class="input-toggle" data-toggle-password="#password">Show</button>
                    </div>
                </div>
                <div class="field">
                    <label for="confirmPassword">Confirm password</label>
                    <input type="password" id="confirmPassword" name="confirmPassword" required minlength="6"
                           autocomplete="new-password" placeholder="Repeat your password" data-match="#password">
                    <span class="field-error" id="confirmPasswordError" hidden>Passwords do not match.</span>
                </div>
            </div>
            <button type="submit" class="btn btn-primary btn-block">Create account</button>
        </form>

        <p class="auth-switch">Already have an account? <a href="${ctx}/login">Sign in</a></p>
    </section>
</div>
<p class="auth-copy">&copy; 2026 OneVistaCare (OVC) &middot; One Platform. Complete Care.</p>
<script src="${ctx}/js/script.js"></script>
<script src="${ctx}/js/validation.js"></script>
</body>
</html>
