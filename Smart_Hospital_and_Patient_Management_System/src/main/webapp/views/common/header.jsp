<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="me" value="${sessionScope.loggedInUser}" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <meta name="description" content="OneVistaCare (OVC) staff workspace &mdash; One Platform. Complete Care.">
    <meta name="theme-color" content="#0e3128">
    <title><c:out value="${empty pageTitle ? 'OneVistaCare' : pageTitle}"/> &middot; OneVistaCare</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/images/favicon.svg">
    <link rel="stylesheet" href="${ctx}/css/base.css">
    <link rel="stylesheet" href="${ctx}/css/layout.css">
    <link rel="stylesheet" href="${ctx}/css/components.css">
    <link rel="stylesheet" href="${ctx}/css/tables.css">
    <link rel="stylesheet" href="${ctx}/css/forms.css">
    <link rel="stylesheet" href="${ctx}/css/prescriptions.css">
    <link rel="stylesheet" href="${ctx}/css/billing.css">
    <link rel="stylesheet" href="${ctx}/css/pages.css">
    <link rel="stylesheet" href="${ctx}/css/dashboard.css">
    <c:if test="${not empty pageCss}">
        <link rel="stylesheet" href="${ctx}/css/${pageCss}.css">
    </c:if>
    <link rel="stylesheet" href="${ctx}/css/responsive.css">
    <link rel="stylesheet" href="${ctx}/css/print.css" media="print">
</head>
<body class="app-body">
<div class="app-shell">
    <%@ include file="sidebar.jsp" %>

    <div class="app-main">
        <header class="topbar">
            <button class="menu-toggle" id="menuToggle" type="button" aria-label="Open navigation" aria-controls="sidebar" aria-expanded="false">
                <span></span><span></span><span></span>
            </button>

            <div class="topbar-title">
                <h1><c:out value="${pageTitle}"/></h1>
                <c:if test="${not empty pageSubtitle}">
                    <p><c:out value="${pageSubtitle}"/></p>
                </c:if>
            </div>

            <div class="topbar-right">
                <c:if test="${activeMenu != 'appointments'}">
                    <a class="btn btn-primary btn-sm topbar-action" href="${ctx}/appointments?action=new">Book appointment</a>
                </c:if>
                <div class="user-chip" title="${me.roleLabel}">
                    <span class="avatar" aria-hidden="true"><c:out value="${me.initials}"/></span>
                    <span class="user-meta">
                        <strong><c:out value="${me.fullName}"/></strong>
                        <small><c:out value="${me.roleLabel}"/></small>
                    </span>
                </div>
                <a class="btn btn-ghost btn-sm" href="${ctx}/logout">Sign out</a>
            </div>
        </header>

        <main class="page">
            <%@ include file="messages.jsp" %>
