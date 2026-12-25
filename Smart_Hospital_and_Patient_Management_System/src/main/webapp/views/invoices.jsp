<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Invoices" />
<c:set var="pageSubtitle" value="Raise bills, track balances and cancel unpaid invoices" />
<c:set var="activeMenu" value="invoices" />
<c:set var="useValidation" value="true" />

<%@ include file="common/header.jsp" %>

<section class="stats-grid stats-grid-4" aria-label="Billing summary">
    <article class="stat-card">
        <div class="stat-info">
            <span class="stat-label">Total billed</span>
            <strong class="stat-value">&#8377;<fmt:formatNumber value="${stats.totalBilled}" pattern="#,##0" /></strong>
            <span class="stat-sub">Invoices raised: ${stats.totalInvoices}</span>
        </div>
        <span class="stat-icon tone-pine" aria-hidden="true">
            <svg viewBox="0 0 24 24"><path d="M4 2v20l2-1 2 1 2-1 2 1 2-1 2 1 2-1 2 1V2l-2 1-2-1-2 1-2-1-2 1-2-1-2 1z"/><path d="M8 8h8M8 12h8M8 16h5"/></svg>
        </span>
    </article>
    <article class="stat-card">
        <div class="stat-info">
            <span class="stat-label">Collected</span>
            <strong class="stat-value">&#8377;<fmt:formatNumber value="${stats.totalRevenue}" pattern="#,##0" /></strong>
            <span class="stat-sub">Payments received</span>
        </div>
        <span class="stat-icon tone-green" aria-hidden="true">
            <svg viewBox="0 0 24 24"><path d="M20 6L9 17l-5-5"/></svg>
        </span>
    </article>
    <article class="stat-card">
        <div class="stat-info">
            <span class="stat-label">Pending</span>
            <strong class="stat-value">&#8377;<fmt:formatNumber value="${stats.pendingRevenue}" pattern="#,##0" /></strong>
            <span class="stat-sub">Outstanding balance</span>
        </div>
        <span class="stat-icon tone-amber" aria-hidden="true">
            <svg viewBox="0 0 24 24"><circle cx="12" cy="12" r="10"/><path d="M12 6v6l4 2"/></svg>
        </span>
    </article>
    <article class="stat-card">
        <div class="stat-info">
            <span class="stat-label">Open invoices</span>
            <strong class="stat-value">${stats.unpaidInvoices}</strong>
            <span class="stat-sub">Unpaid or partially paid</span>
        </div>
        <span class="stat-icon tone-info" aria-hidden="true">
            <svg viewBox="0 0 24 24"><rect x="2" y="5" width="20" height="14" rx="2"/><path d="M2 10h20"/></svg>
        </span>
    </article>
</section>

<div class="toolbar">
    <form class="filters" method="get" action="${ctx}/invoices" role="search">
        <div class="field-inline field-grow">
            <label class="sr-only" for="keyword">Search invoices</label>
            <input type="search" id="keyword" name="keyword" value="<c:out value='${keyword}'/>"
                   placeholder="Search by invoice number or patient">
        </div>
        <div class="field-inline">
            <label class="sr-only" for="status">Status</label>
            <select id="status" name="status" data-auto-submit>
                <option value="">All statuses</option>
                <option value="UNPAID" ${status == 'UNPAID' ? 'selected' : ''}>Unpaid</option>
                <option value="PARTIAL" ${status == 'PARTIAL' ? 'selected' : ''}>Partially paid</option>
                <option value="PAID" ${status == 'PAID' ? 'selected' : ''}>Paid</option>
                <option value="CANCELLED" ${status == 'CANCELLED' ? 'selected' : ''}>Cancelled</option>
            </select>
        </div>
        <button class="btn btn-outline" type="submit">Filter</button>
        <c:if test="${not empty keyword or not empty status}">
            <a class="btn btn-ghost" href="${ctx}/invoices">Clear</a>
        </c:if>
    </form>
    <c:choose>
        <c:when test="${showForm}">
            <a class="btn btn-ghost" href="${ctx}/invoices">Close form</a>
        </c:when>
        <c:otherwise>
            <a class="btn btn-primary" href="${ctx}/invoices?action=new">New invoice</a>
        </c:otherwise>
    </c:choose>
</div>

<c:if test="${showForm}">
    <form class="form" method="post" action="${ctx}/invoices" data-validate data-submit-once id="invoiceForm">
        <input type="hidden" name="action" value="create">
        <section class="card form-card">
            <div class="card-head">
                <div>
                    <h2 class="card-title">Create invoice</h2>
                    <p class="card-sub">An invoice number is generated automatically. The total updates as you type.</p>
                </div>
            </div>
            <div class="card-body">
                <div class="form-grid form-grid-3">
                    <div class="field">
                        <label for="patientId">Patient</label>
                        <select id="patientId" name="patientId" required>
                            <option value="">Select patient</option>
                            <c:forEach var="p" items="${patients}">
                                <option value="${p.id}" ${not empty invoice && not empty invoice.patient && invoice.patient.id == p.id ? 'selected' : ''}>
                                    <c:out value="${p.fullName}"/> (${p.patientCode})
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="field">
                        <label for="issueDate">Issue date</label>
                        <input type="date" id="issueDate" name="issueDate" required data-default-today
                               value="${not empty invoice && not empty invoice.issueDate ? invoice.issueDate : ''}">
                    </div>
                    <div class="field">
                        <label for="dueDate">Due date <span class="optional">(optional)</span></label>
                        <input type="date" id="dueDate" name="dueDate"
                               value="${not empty invoice && not empty invoice.dueDate ? invoice.dueDate : ''}">
                    </div>
                    <div class="field">
                        <label for="consultationFee">Consultation fee (&#8377;)</label>
                        <input type="number" id="consultationFee" name="consultationFee" min="0" step="0.01" data-amount
                               placeholder="0.00" value="${not empty invoice && not empty invoice.consultationFee ? invoice.consultationFee : ''}">
                    </div>
                    <div class="field">
                        <label for="medicineCharges">Medicine charges (&#8377;)</label>
                        <input type="number" id="medicineCharges" name="medicineCharges" min="0" step="0.01" data-amount
                               placeholder="0.00" value="${not empty invoice && not empty invoice.medicineCharges ? invoice.medicineCharges : ''}">
                    </div>
                    <div class="field">
                        <label for="otherCharges">Other charges (&#8377;)</label>
                        <input type="number" id="otherCharges" name="otherCharges" min="0" step="0.01" data-amount
                               placeholder="0.00" value="${not empty invoice && not empty invoice.otherCharges ? invoice.otherCharges : ''}">
                    </div>
                    <div class="field">
                        <label for="discount">Discount (&#8377;)</label>
                        <input type="number" id="discount" name="discount" min="0" step="0.01" data-amount="discount"
                               placeholder="0.00" value="${not empty invoice && not empty invoice.discount ? invoice.discount : ''}">
                    </div>
                    <div class="field span-2">
                        <label for="notes">Notes <span class="optional">(optional)</span></label>
                        <input type="text" id="notes" name="notes" maxlength="500"
                               placeholder="e.g. Includes dressing charges for 3 visits"
                               value="<c:out value='${not empty invoice ? invoice.notes : param.notes}'/>">
                    </div>
                    <div class="invoice-total-box">
                        <span>Invoice total</span>
                        <strong>&#8377;<span id="invoiceTotal">0.00</span></strong>
                    </div>
                </div>
            </div>
        </section>
        <div class="form-actions">
            <button class="btn btn-primary" type="submit">Create invoice</button>
            <a class="btn btn-ghost" href="${ctx}/invoices">Cancel</a>
        </div>
    </form>
</c:if>

<section class="card">
    <div class="card-head">
        <div>
            <h2 class="card-title">Invoice register</h2>
            <p class="card-sub">Invoices found: <c:out value="${fn:length(invoices)}"/></p>
        </div>
    </div>
    <c:choose>
        <c:when test="${empty invoices}">
            <div class="empty-state">
                <p>No invoices match the selected filters.</p>
                <a class="btn btn-outline btn-sm" href="${ctx}/invoices">Show all invoices</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table class="table">
                    <thead>
                    <tr>
                        <th>Invoice</th>
                        <th>Patient</th>
                        <th class="num">Total</th>
                        <th class="num">Paid</th>
                        <th class="num">Balance</th>
                        <th>Status</th>
                        <th class="actions-cell">Actions</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="inv" items="${invoices}">
                        <tr>
                            <td>
                                <div class="person-name mono">${inv.invoiceNumber}</div>
                                <div class="person-sub">
                                    Issued ${inv.issueDateText}<c:if test="${not empty inv.dueDate}"> &middot; due ${inv.dueDateText}</c:if>
                                </div>
                            </td>
                            <td>
                                <div class="person-name"><c:out value="${inv.patient.fullName}"/></div>
                                <div class="person-sub">${inv.patient.patientCode}</div>
                            </td>
                            <td class="num">&#8377;<fmt:formatNumber value="${inv.totalAmount}" pattern="#,##0.00" /></td>
                            <td class="num">&#8377;<fmt:formatNumber value="${inv.paidAmount}" pattern="#,##0.00" /></td>
                            <td class="num"><strong>&#8377;<fmt:formatNumber value="${inv.balance}" pattern="#,##0.00" /></strong></td>
                            <td>
                                <span class="badge ${inv.status == 'PAID' ? 'badge-green' : (inv.status == 'PARTIAL' ? 'badge-amber' : (inv.status == 'CANCELLED' ? 'badge-gray' : 'badge-red'))}">${inv.statusLabel}</span>
                            </td>
                            <td class="actions-cell">
                                <div class="row-actions">
                                    <c:if test="${inv.payable}">
                                        <a class="btn btn-primary btn-sm" href="${ctx}/payments?invoiceId=${inv.id}">Pay</a>
                                    </c:if>
                                    <c:if test="${not inv.cancelled and inv.paidAmount == 0}">
                                        <form class="inline-form" method="post" action="${ctx}/invoices"
                                              data-confirm="Cancel invoice ${inv.invoiceNumber}?">
                                            <input type="hidden" name="action" value="cancel">
                                            <input type="hidden" name="id" value="${inv.id}">
                                            <button class="btn btn-ghost btn-sm" type="submit">Cancel</button>
                                        </form>
                                    </c:if>
                                    <form class="inline-form" method="post" action="${ctx}/invoices"
                                          data-confirm="Delete invoice ${inv.invoiceNumber} permanently?">
                                        <input type="hidden" name="action" value="delete">
                                        <input type="hidden" name="id" value="${inv.id}">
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
