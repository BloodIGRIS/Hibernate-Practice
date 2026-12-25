/* ==========================================================================
   OneVistaCare (OVC) - shared interface behaviour
   Sidebar drawer, alerts, password toggles, inline confirmations, medicine
   rows, invoice total and payment helpers.
   ========================================================================== */
(function (window, document) {
    'use strict';

    function ready(fn) {
        if (document.readyState === 'loading') {
            document.addEventListener('DOMContentLoaded', fn);
        } else {
            fn();
        }
    }

    function initSidebar() {
        var body = document.body;
        var toggle = document.getElementById('menuToggle');
        var overlay = document.getElementById('sidebarOverlay');
        var sidebar = document.getElementById('sidebar');

        function setOpen(open) {
            body.classList.toggle('sidebar-open', open);
            if (toggle) {
                toggle.setAttribute('aria-expanded', open ? 'true' : 'false');
            }
        }

        if (toggle) {
            toggle.addEventListener('click', function () {
                setOpen(!body.classList.contains('sidebar-open'));
            });
        }
        if (overlay) {
            overlay.addEventListener('click', function () {
                setOpen(false);
            });
        }
        document.addEventListener('keydown', function (event) {
            if ((event.key === 'Escape' || event.key === 'Esc') && body.classList.contains('sidebar-open')) {
                setOpen(false);
            }
        });
        if (sidebar) {
            sidebar.addEventListener('click', function (event) {
                var link = event.target.closest ? event.target.closest('a') : null;
                if (link && window.matchMedia('(max-width: 1024px)').matches) {
                    setOpen(false);
                }
            });
        }
    }

    function initDismiss() {
        document.addEventListener('click', function (event) {
            var button = event.target.closest ? event.target.closest('[data-dismiss]') : null;
            if (!button) {
                return;
            }
            var alert = button.closest('.alert');
            if (alert && alert.parentNode) {
                alert.parentNode.removeChild(alert);
            }
        });
    }

    function initPasswordToggles() {
        var toggles = document.querySelectorAll('[data-toggle-password]');
        Array.prototype.forEach.call(toggles, function (button) {
            button.addEventListener('click', function () {
                var selector = button.getAttribute('data-toggle-password');
                var input = selector ? document.querySelector(selector) : null;
                if (!input) {
                    return;
                }
                var show = input.type === 'password';
                input.type = show ? 'text' : 'password';
                button.textContent = show ? 'Hide' : 'Show';
                button.setAttribute('aria-label', show ? 'Hide password' : 'Show password');
                button.setAttribute('aria-pressed', show ? 'true' : 'false');
            });
        });
    }

    function initAutoSubmit() {
        var fields = document.querySelectorAll('[data-auto-submit]');
        Array.prototype.forEach.call(fields, function (field) {
            field.addEventListener('change', function () {
                var form = field.form;
                if (!form) {
                    return;
                }
                if (typeof form.requestSubmit === 'function') {
                    form.requestSubmit();
                } else {
                    form.submit();
                }
            });
        });
    }

    function initConfirmAndOnce() {
        document.addEventListener('submit', function (event) {
            var form = event.target;
            if (!form || form.tagName !== 'FORM') {
                return;
            }

            var message = form.getAttribute('data-confirm');
            if (message && form.getAttribute('data-confirmed') !== '1') {
                event.preventDefault();
                if (window.confirm(message)) {
                    form.setAttribute('data-confirmed', '1');
                    if (typeof form.requestSubmit === 'function') {
                        form.requestSubmit();
                    } else {
                        form.submit();
                    }
                }
                return;
            }

            if (form.hasAttribute('data-submit-once')) {
                // Wait for other submit listeners (validation) before locking buttons.
                window.setTimeout(function () {
                    if (event.defaultPrevented) {
                        return;
                    }
                    var buttons = form.querySelectorAll('button[type="submit"], button:not([type])');
                    Array.prototype.forEach.call(buttons, function (button) {
                        if (button.disabled) {
                            return;
                        }
                        button.disabled = true;
                        button.classList.add('is-loading');
                        button.textContent = 'Please wait\u2026';
                    });
                }, 0);
            }
        });
    }

    function initMedicineRows() {
        var addButton = document.querySelector('[data-add-medicine]');
        var body = document.getElementById('medicineRows');
        var template = document.getElementById('medicineRowTemplate');

        if (addButton && body && template) {
            addButton.addEventListener('click', function () {
                var row = template.content && template.content.firstElementChild
                    ? template.content.firstElementChild.cloneNode(true)
                    : null;
                if (!row) {
                    return;
                }
                body.appendChild(row);
                var firstInput = row.querySelector('input');
                if (firstInput) {
                    firstInput.focus();
                }
            });
        }

        document.addEventListener('click', function (event) {
            var button = event.target.closest ? event.target.closest('[data-remove-row]') : null;
            if (!button) {
                return;
            }
            var row = button.closest('tr');
            if (!row || !row.parentNode) {
                return;
            }
            var rows = row.parentNode.querySelectorAll('tr');
            if (rows.length > 1) {
                row.parentNode.removeChild(row);
            } else {
                // Always keep at least one row: clear it instead of removing it.
                var inputs = row.querySelectorAll('input');
                Array.prototype.forEach.call(inputs, function (input) {
                    input.value = '';
                });
                if (inputs.length) {
                    inputs[0].focus();
                }
            }
        });
    }

    function initInvoiceTotal() {
        var form = document.getElementById('invoiceForm');
        var totalElement = document.getElementById('invoiceTotal');
        if (!form || !totalElement) {
            return;
        }

        function computeTotal() {
            var total = 0;
            var inputs = form.querySelectorAll('[data-amount]');
            Array.prototype.forEach.call(inputs, function (input) {
                var value = parseFloat(input.value);
                if (isNaN(value)) {
                    value = 0;
                }
                if (input.getAttribute('data-amount') === 'discount') {
                    total -= value;
                } else {
                    total += value;
                }
            });
            if (total < 0) {
                total = 0;
            }
            totalElement.textContent = total.toLocaleString('en-US', {
                minimumFractionDigits: 2,
                maximumFractionDigits: 2
            });
        }

        var amountInputs = form.querySelectorAll('[data-amount]');
        Array.prototype.forEach.call(amountInputs, function (input) {
            input.addEventListener('input', computeTotal);
            input.addEventListener('change', computeTotal);
        });
        computeTotal();
    }

    function initPayments() {
        var select = document.querySelector('[data-invoice-select]');
        var amountInput = document.getElementById('amount');
        if (!select || !amountInput) {
            return;
        }

        function selectedBalance() {
            var option = select.options[select.selectedIndex];
            if (!option) {
                return null;
            }
            var raw = option.getAttribute('data-balance');
            if (raw === null || raw === '') {
                return null;
            }
            var value = parseFloat(raw);
            return isNaN(value) ? null : value;
        }

        select.addEventListener('change', function () {
            var balance = selectedBalance();
            amountInput.value = balance === null ? '' : balance.toFixed(2);
            amountInput.dispatchEvent(new Event('input', { bubbles: true }));
        });

        var payFull = document.querySelector('[data-pay-full]');
        if (payFull) {
            payFull.addEventListener('click', function () {
                var balance = selectedBalance();
                if (balance === null) {
                    amountInput.focus();
                    return;
                }
                amountInput.value = balance.toFixed(2);
                amountInput.dispatchEvent(new Event('input', { bubbles: true }));
                amountInput.focus();
                amountInput.select();
            });
        }
    }

    function initDefaultDates() {
        var fields = document.querySelectorAll('input[data-default-today]');
        Array.prototype.forEach.call(fields, function (input) {
            if (input.value) {
                return;
            }
            var now = new Date();
            var year = now.getFullYear();
            var month = String(now.getMonth() + 1).padStart(2, '0');
            var day = String(now.getDate()).padStart(2, '0');
            input.value = year + '-' + month + '-' + day;
        });
    }

    function initBookingMode() {
        var form = document.querySelector('[data-booking-mode-form]');
        if (!form) {
            return;
        }
        var radios = form.querySelectorAll('input[name="patientMode"]');
        var existing = form.querySelector('[data-existing-patient]');
        var panel = form.querySelector('[data-new-patient]');
        if (!radios.length) {
            return;
        }

        function setDisabled(container, disabled) {
            if (!container) {
                return;
            }
            var controls = container.querySelectorAll('input, select, textarea');
            Array.prototype.forEach.call(controls, function (control) {
                control.disabled = disabled;
            });
        }

        function sync() {
            var selected = form.querySelector('input[name="patientMode"]:checked');
            var isNew = selected && selected.value === 'new';
            if (existing) {
                existing.hidden = isNew;
                setDisabled(existing, isNew);
            }
            if (panel) {
                panel.hidden = !isNew;
                setDisabled(panel, !isNew);
            }
            Array.prototype.forEach.call(radios, function (radio) {
                var option = radio.closest ? radio.closest('.mode-option') : null;
                if (option) {
                    option.classList.toggle('is-selected', radio.checked);
                }
            });
        }

        Array.prototype.forEach.call(radios, function (radio) {
            radio.addEventListener('change', sync);
        });
        sync();
    }

    function initPrint() {
        var buttons = document.querySelectorAll('[data-print]');
        Array.prototype.forEach.call(buttons, function (button) {
            button.addEventListener('click', function () {
                window.print();
            });
        });
    }

    ready(function () {
        initSidebar();
        initDismiss();
        initPasswordToggles();
        initAutoSubmit();
        initConfirmAndOnce();
        initMedicineRows();
        initInvoiceTotal();
        initPayments();
        initDefaultDates();
        initBookingMode();
        initPrint();
    });
})(window, document);
