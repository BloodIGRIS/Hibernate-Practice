<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Payments" />
<c:set var="pageSubtitle" value="Record collections against invoices and review receipts" />
<c:set var="activeMenu" value="payments" />
<c:set var="useValidation" value="true" />

<c:set var="selectedInvoice" value="" />
<c:forEach var="inv" items="${invoices}">
    <c:if test="${not empty selectedInvoiceId && inv.id == selectedInvoiceId}">
        <c:set var="selectedInvoice" value="${inv}" />
    </c:if>
</c:forEach>

<%@ include file="common/header.jsp" %>

<section class="stats-grid stats-grid-2" aria-label="Payment summary">
    <article class="stat-card">
        <div class="stat-info">
            <span class="stat-label">Total collected</span>
            <strong class="stat-value">&#8377;<fmt:formatNumber value="${totalCollected}" pattern="#,##0.00" /></strong>
            <span class="stat-sub">All payments recorded</span>
        </div>
        <span class="stat-icon tone-green" aria-hidden="true">
            <svg viewBox="0 0 24 24"><path d="M6 3h12"/><path d="M6 8h12"/><path d="m6 13 8.5 8"/><path d="M6 13h3"/><path d="M9 13c6.667 0 6.667-10 0-10"/></svg>
        </span>
    </article>
    <article class="stat-card">
        <div class="stat-info">
            <span class="stat-label">Payments recorded</span>
            <strong class="stat-value">${fn:length(payments)}</strong>
            <span class="stat-sub">Matching the current search</span>
        </div>
        <span class="stat-icon tone-pine" aria-hidden="true">
            <svg viewBox="0 0 24 24"><rect x="2" y="5" width="20" height="14" rx="2"/><path d="M2 10h20"/><path d="M6 15h4"/></svg>
        </span>
    </article>
</section>

<div class="dept-layout">
    <section class="card form-card form-aside">
        <div class="card-head">
            <div>
                <h2 class="card-title">Record a payment</h2>
                <p class="card-sub">Only invoices with an outstanding balance are listed.</p>
            </div>
        </div>
        <div class="card-body">
            <c:set var="payableCount" value="0" />
            <c:forEach var="inv" items="${invoices}">
                <c:if test="${inv.payable}"><c:set var="payableCount" value="${payableCount + 1}" /></c:if>
            </c:forEach>

            <form class="form" method="post" action="${ctx}/payments" data-validate data-submit-once>
                <input type="hidden" name="action" value="create">
                <div class="form-grid form-grid-1">
                    <div class="field">
                        <label for="invoiceId">Invoice</label>
                        <select id="invoiceId" name="invoiceId" required data-invoice-select>
                            <option value="">Select invoice</option>
                            <c:forEach var="inv" items="${invoices}">
                                <c:if test="${inv.payable}">
                                    <option value="${inv.id}" data-balance="${inv.balance}"
                                        ${(not empty selectedInvoiceId && inv.id == selectedInvoiceId) or (empty selectedInvoiceId && not empty param.invoiceId && param.invoiceId == inv.id) ? 'selected' : ''}>
                                        ${inv.invoiceNumber} &ndash; <c:out value="${inv.patient.fullName}"/> (balance &#8377;<fmt:formatNumber value="${inv.balance}" pattern="#,##0.00" />)
                                    </option>
                                </c:if>
                            </c:forEach>
                        </select>
                        <c:if test="${payableCount == 0}">
                            <span class="hint">There are no invoices with a pending balance right now.</span>
                        </c:if>
                    </div>
                    <div class="field">
                        <label for="amount">Payment amount (&#8377;)</label>
                        <div class="input-with-btn">
                            <input type="number" id="amount" name="amount" required min="0.01" step="0.01"
                                   placeholder="0.00"
                                   value="${not empty param.amount ? param.amount : (not empty selectedInvoice ? selectedInvoice.balance : '')}">
                            <button class="btn btn-outline btn-sm" type="button" data-pay-full>Pay full balance</button>
                        </div>
                        <span class="field-error" aria-live="polite"></span>
                    </div>
                    <div class="field">
                        <label for="paymentMethod">Payment method</label>
                        <select id="paymentMethod" name="paymentMethod" required>
                            <option value="CASH" ${param.paymentMethod == 'CARD' || param.paymentMethod == 'UPI' || param.paymentMethod == 'NET_BANKING' || param.paymentMethod == 'INSURANCE' ? '' : 'selected'}>Cash</option>
                            <option value="CARD" ${param.paymentMethod == 'CARD' ? 'selected' : ''}>Card</option>
                            <option value="UPI" ${param.paymentMethod == 'UPI' ? 'selected' : ''}>UPI</option>
                            <option value="NET_BANKING" ${param.paymentMethod == 'NET_BANKING' ? 'selected' : ''}>Net banking</option>
                            <option value="INSURANCE" ${param.paymentMethod == 'INSURANCE' ? 'selected' : ''}>Insurance</option>
                        </select>
                    </div>
                    <div class="field">
                        <label for="transactionReference">Transaction reference <span class="optional">(optional)</span></label>
                        <input type="text" id="transactionReference" name="transactionReference" maxlength="100"
                               placeholder="e.g. UPI ref / card auth code" value="<c:out value='${param.transactionReference}'/>">
                    </div>
                    <div class="field">
                        <label for="notes">Notes <span class="optional">(optional)</span></label>
                        <textarea id="notes" name="notes" maxlength="500" placeholder="e.g. Part payment by attendant"><c:out value="${param.notes}"/></textarea>
                    </div>
                </div>
                <div class="form-actions form-actions-left">
                    <button class="btn btn-primary" type="submit">Record payment</button>
                    <a class="btn btn-ghost" href="${ctx}/payments">Reset</a>
                </div>
            </form>
        </div>
    </section>

    <div class="dept-main">
        <section class="card">
            <div class="card-head">
                <div>
                    <h2 class="card-title">Payment history</h2>
                    <p class="card-sub">Newest receipts appear first</p>
                </div>
                <form class="filters filters-sm" method="get" action="${ctx}/payments" role="search">
                    <div class="field-inline">
                        <label class="sr-only" for="keyword">Search payments</label>
                        <input type="search" id="keyword" name="keyword" value="<c:out value='${keyword}'/>"
                               placeholder="Invoice, patient or reference">
                    </div>
                    <button class="btn btn-outline btn-sm" type="submit">Search</button>
                    <c:if test="${not empty keyword}">
                        <a class="btn btn-ghost btn-sm" href="${ctx}/payments">Clear</a>
                    </c:if>
                </form>
            </div>
            <c:choose>
                <c:when test="${empty payments}">
                    <div class="empty-state">
                        <p><c:choose><c:when test="${not empty keyword}">No payments match your search.</c:when><c:otherwise>No payments have been recorded yet. Use the form to record the first one.</c:otherwise></c:choose></p>
                        <c:if test="${not empty keyword}">
                            <a class="btn btn-outline btn-sm" href="${ctx}/payments">Show all payments</a>
                        </c:if>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="table-wrap">
                        <table class="table">
                            <thead>
                            <tr>
                                <th>Receipt</th>
                                <th>Invoice</th>
                                <th>Method</th>
                                <th class="num">Amount</th>
                                <th class="actions-cell">Actions</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="pay" items="${payments}">
                                <tr>
                                    <td>
                                        <div class="person-name">${pay.paymentDateText}</div>
                                        <div class="person-sub">Received by <c:out value="${empty pay.receivedBy ? '-' : pay.receivedBy}"/></div>
                                    </td>
                                    <td>
                                        <div class="person-name mono">${pay.invoice.invoiceNumber}</div>
                                        <div class="person-sub"><c:out value="${pay.invoice.patient.fullName}"/></div>
                                    </td>
                                    <td>
                                        <span class="badge badge-blue">${pay.methodLabel}</span>
                                        <c:if test="${not empty pay.transactionReference}">
                                            <div class="person-sub">Ref: <c:out value="${pay.transactionReference}"/></div>
                                        </c:if>
                                        <c:if test="${not empty pay.notes}">
                                            <div class="person-sub"><c:out value="${pay.notes}"/></div>
                                        </c:if>
                                    </td>
                                    <td class="num">&#8377;<fmt:formatNumber value="${pay.amount}" pattern="#,##0.00" /></td>
                                    <td class="actions-cell">
                                        <div class="row-actions">
                                            <form class="inline-form" method="post" action="${ctx}/payments"
                                                  data-confirm="Delete this payment of Rs. ${pay.amount}? The invoice balance will be restored.">
                                                <input type="hidden" name="action" value="delete">
                                                <input type="hidden" name="id" value="${pay.id}">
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
    </div>
</div>

<%@ include file="common/footer.jsp" %>
