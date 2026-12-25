/* ==========================================================================
   OneVistaCare (OVC) - client-side form validation
   Works with forms marked data-validate, data-password-form or
   data-medicine-form and shows friendly inline .field-error messages
   instead of the browser's default bubbles.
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

    function errorElement(input) {
        var field = input.closest ? input.closest('.field') : null;
        if (!field) {
            return null;
        }
        var err = field.querySelector('.field-error');
        if (!err) {
            err = document.createElement('span');
            err.className = 'field-error';
            err.setAttribute('aria-live', 'polite');
            field.appendChild(err);
        }
        return err;
    }

    function setError(input, message) {
        var err = errorElement(input);
        if (err) {
            err.textContent = message;
            err.hidden = false;
            err.classList.add('show');
        }
        input.classList.add('is-invalid');
        input.setAttribute('aria-invalid', 'true');
    }

    function clearError(input) {
        var err = errorElement(input);
        if (err) {
            err.textContent = '';
            err.hidden = true;
            err.classList.remove('show');
        }
        input.classList.remove('is-invalid');
        input.removeAttribute('aria-invalid');
    }

    function isSkipped(input) {
        var type = (input.type || '').toLowerCase();
        return input.disabled || input.readOnly
            || type === 'hidden' || type === 'submit' || type === 'button'
            || type === 'reset' || type === 'checkbox' || type === 'radio'
            || type === 'file';
    }

    /**
     * Returns true when the field is valid. On failure it marks the field
     * and writes a message into the sibling .field-error element.
     */
    function validateField(input, form) {
        if (isSkipped(input)) {
            return true;
        }
        var type = (input.type || '').toLowerCase();
        var value = input.value;
        var validity = input.validity || {};

        // Optional password on the edit-user form: blank means "keep current".
        if (type === 'password' && !input.required && value === '') {
            return true;
        }

        if (input.required && (type === 'text' || type === 'password' || type === 'tel' || type === 'email') && value.trim() === '') {
            setError(input, 'This field is required.');
            return false;
        }
        if (validity.valueMissing) {
            setError(input, input.tagName === 'SELECT' ? 'Please choose an option.' : 'This field is required.');
            return false;
        }
        if (validity.typeMismatch) {
            setError(input, type === 'email' ? 'Please enter a valid email address.' : 'Please enter a valid value.');
            return false;
        }
        if (validity.patternMismatch) {
            setError(input, input.title || 'Please match the requested format.');
            return false;
        }
        if (input.minLength > 0 && value.length > 0 && value.length < input.minLength) {
            setError(input, 'Please enter at least ' + input.minLength + ' characters.');
            return false;
        }
        if (validity.rangeUnderflow) {
            setError(input, 'Please enter a value of at least ' + input.min + '.');
            return false;
        }
        if (validity.rangeOverflow) {
            setError(input, 'Please enter a value no greater than ' + input.max + '.');
            return false;
        }
        if (validity.stepMismatch) {
            setError(input, 'Please enter a valid amount.');
            return false;
        }
        if (validity.badInput) {
            setError(input, 'Please enter a valid value.');
            return false;
        }

        // Confirm-password style rule: field value must equal the target field.
        var matchSelector = input.getAttribute('data-match');
        if (matchSelector) {
            var target = form.querySelector(matchSelector);
            if (target && value !== target.value) {
                setError(input, 'Passwords do not match.');
                return false;
            }
        }
        return true;
    }

    function validateForm(form) {
        var valid = true;
        var firstInvalid = null;
        var controls = form.querySelectorAll('input, select, textarea');

        Array.prototype.forEach.call(controls, function (input) {
            if (isSkipped(input)) {
                return;
            }
            if (validateField(input, form)) {
                clearError(input);
            } else {
                valid = false;
                if (!firstInvalid) {
                    firstInvalid = input;
                }
            }
        });

        // Prescription form: at least one medicine must be named.
        if (form.hasAttribute('data-medicine-form')) {
            var names = form.querySelectorAll('input[name="medicineName"]');
            var hasMedicine = false;
            Array.prototype.forEach.call(names, function (input) {
                if (input.value.trim() !== '') {
                    hasMedicine = true;
                }
            });
            var existing = form.querySelector('.med-error');
            if (!hasMedicine) {
                valid = false;
                if (!existing) {
                    var rows = form.querySelector('#medicineRows');
                    var wrap = rows ? rows.closest('.table-wrap') : null;
                    var message = document.createElement('p');
                    message.className = 'field-error show med-error';
                    message.setAttribute('role', 'alert');
                    message.style.padding = '10px 20px 14px';
                    message.textContent = 'Add at least one medicine with a name.';
                    if (wrap && wrap.parentNode) {
                        wrap.parentNode.insertBefore(message, wrap.nextSibling);
                    } else {
                        form.appendChild(message);
                    }
                }
                if (!firstInvalid && names.length) {
                    firstInvalid = names[0];
                }
            } else if (existing) {
                existing.parentNode.removeChild(existing);
            }
        }
        return { valid: valid, firstInvalid: firstInvalid };
    }

    function handleLiveInput(form, input) {
        if (!input || !input.matches || !input.matches('input, select, textarea')) {
            return;
        }
        if (isSkipped(input)) {
            return;
        }
        if (input.classList.contains('is-invalid') && validateField(input, form)) {
            clearError(input);
        }

        // Keep the confirm field's error state in sync while either field changes.
        if (input.id === 'password') {
            var confirm = form.querySelector('[data-match="#password"]');
            if (confirm && confirm.classList.contains('is-invalid') && confirm.value === input.value) {
                clearError(confirm);
            }
        }
        if (input.hasAttribute('data-match')) {
            var target = form.querySelector(input.getAttribute('data-match'));
            if (target && input.classList.contains('is-invalid') && input.value === target.value) {
                clearError(input);
            }
        }

        // Remove the "add a medicine" message as soon as one is filled in.
        if (form.hasAttribute('data-medicine-form') && input.name === 'medicineName') {
            var warning = form.querySelector('.med-error');
            if (warning) {
                var any = false;
                Array.prototype.forEach.call(form.querySelectorAll('input[name="medicineName"]'), function (name) {
                    if (name.value.trim() !== '') {
                        any = true;
                    }
                });
                if (any) {
                    warning.parentNode.removeChild(warning);
                }
            }
        }
    }

    function init() {
        var selector = 'form[data-validate], form[data-password-form], form[data-medicine-form]';
        var forms = document.querySelectorAll(selector);
        Array.prototype.forEach.call(forms, function (form) {
            // Our inline messages replace the browser's native bubbles.
            form.setAttribute('novalidate', 'novalidate');

            form.addEventListener('submit', function (event) {
                var result = validateForm(form);
                if (!result.valid) {
                    event.preventDefault();
                    if (result.firstInvalid) {
                        result.firstInvalid.focus();
                        if (typeof result.firstInvalid.scrollIntoView === 'function') {
                            result.firstInvalid.scrollIntoView({ block: 'center', behavior: 'smooth' });
                        }
                    }
                }
            });

            function liveHandler(event) {
                handleLiveInput(form, event.target);
            }
            form.addEventListener('input', liveHandler);
            form.addEventListener('change', liveHandler);
        });
    }

    ready(init);
})(window, document);
