/**
 * AfricaLink-Social — Validation des formulaires et interactions UI.
 */
(function () {
    "use strict";

    var EMAIL_REGEX = /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/;
    var PHONE_REGEX = /^[+\d\s().-]{6,20}$/;
    var MIN_PASSWORD_LENGTH = 8;

    document.addEventListener("DOMContentLoaded", function () {
        initMobileNav();
        initPasswordToggles();
        initLoginValidation();
        initRegisterValidation();
    });

    function initMobileNav() {
        var toggleBtn = document.getElementById("navToggle");
        var nav = document.getElementById("mainNav");
        if (!toggleBtn || !nav) {
            return;
        }

        toggleBtn.addEventListener("click", function () {
            var isOpen = nav.classList.toggle("is-open");
            toggleBtn.setAttribute("aria-expanded", String(isOpen));
        });
    }

    function initPasswordToggles() {
        var buttons = document.querySelectorAll(".toggle-password");
        buttons.forEach(function (btn) {
            btn.addEventListener("click", function () {
                var targetId = btn.getAttribute("data-target");
                var input = document.getElementById(targetId);
                if (!input) {
                    return;
                }

                var isHidden = input.type === "password";
                input.type = isHidden ? "text" : "password";
                btn.classList.toggle("is-visible", isHidden);
                btn.setAttribute("aria-pressed", String(isHidden));
                btn.setAttribute(
                    "aria-label",
                    isHidden ? "Masquer le mot de passe" : "Afficher le mot de passe"
                );
            });
        });
    }

    function initLoginValidation() {
        var form = document.getElementById("loginForm");
        if (!form) {
            return;
        }

        var fields = [
            {
                input: document.getElementById("loginEmail"),
                errorEl: document.getElementById("loginEmailError"),
                validator: validateEmail
            },
            {
                input: document.getElementById("loginPassword"),
                errorEl: document.getElementById("loginPasswordError"),
                validator: function (value) {
                    return value.length === 0
                        ? "Veuillez saisir votre mot de passe."
                        : "";
                }
            }
        ];

        bindFormValidation(form, fields);
    }

    function initRegisterValidation() {
        var form = document.getElementById("registerForm");
        if (!form) {
            return;
        }

        var termsCheckbox = document.getElementById("registerTerms");
        var termsErrorEl = document.getElementById("registerTermsError");

        var fields = [
            {
                input: document.getElementById("registerPrenom"),
                errorEl: document.getElementById("registerPrenomError"),
                validator: function (value) {
                    return validateRequiredText(value, "Le prénom", 2);
                }
            },
            {
                input: document.getElementById("registerNom"),
                errorEl: document.getElementById("registerNomError"),
                validator: function (value) {
                    return validateRequiredText(value, "Le nom", 2);
                }
            },
            {
                input: document.getElementById("registerEmail"),
                errorEl: document.getElementById("registerEmailError"),
                validator: validateEmail
            },
            {
                input: document.getElementById("registerPassword"),
                errorEl: document.getElementById("registerPasswordError"),
                validator: validateNewPassword
            },
            {
                input: document.getElementById("registerPhone"),
                errorEl: document.getElementById("registerPhoneError"),
                validator: validateOptionalPhone
            },
            {
                input: document.getElementById("registerCountry"),
                errorEl: document.getElementById("registerCountryError"),
                validator: function (value) {
                    return validateRequiredText(value, "Le pays", 2);
                }
            },
            {
                input: document.getElementById("registerCity"),
                errorEl: document.getElementById("registerCityError"),
                validator: function (value) {
                    return validateRequiredText(value, "La ville", 2);
                }
            },
            {
                input: termsCheckbox,
                errorEl: termsErrorEl,
                isCheckbox: true,
                validator: function () {
                    return termsCheckbox && termsCheckbox.checked
                        ? ""
                        : "Veuillez accepter les conditions d'utilisation et la politique de confidentialité.";
                }
            }
        ];

        bindFormValidation(form, fields);
    }

    function bindFormValidation(form, fields) {
        fields.forEach(function (field) {
            if (!field.input) {
                return;
            }

            var eventName = field.isCheckbox ? "change" : "blur";
            field.input.addEventListener(eventName, function () {
                validateSingleField(field);
            });

            if (!field.isCheckbox) {
                field.input.addEventListener("input", function () {
                    if (field.input.classList.contains("input-error")) {
                        validateSingleField(field);
                    }
                });
            }
        });

        form.addEventListener("submit", function (event) {
            var firstInvalidInput = null;

            fields.forEach(function (field) {
                var isValid = validateSingleField(field);
                if (!isValid && !firstInvalidInput && field.input) {
                    firstInvalidInput = field.input;
                }
            });

            if (firstInvalidInput) {
                event.preventDefault();
                firstInvalidInput.focus();
            }
        });
    }

    function validateSingleField(field) {
        if (!field.input || !field.errorEl) {
            return true;
        }

        var errorMessage = field.validator(field.input.value);
        field.errorEl.textContent = errorMessage;

        if (errorMessage) {
            field.input.classList.add("input-error");
            field.input.setAttribute("aria-invalid", "true");
            return false;
        }

        field.input.classList.remove("input-error");
        field.input.removeAttribute("aria-invalid");
        return true;
    }

    function validateRequiredText(value, label, minLen) {
        var trimmed = value.trim();
        if (trimmed.length === 0) {
            return label + " est obligatoire.";
        }
        if (trimmed.length < minLen) {
            return label + " doit contenir au moins " + minLen + " caractères.";
        }
        return "";
    }

    function validateEmail(value) {
        var trimmed = value.trim();
        if (trimmed.length === 0) {
            return "L'adresse e-mail est obligatoire.";
        }
        if (!EMAIL_REGEX.test(trimmed)) {
            return "Veuillez saisir une adresse e-mail valide (ex. nom@domaine.com).";
        }
        return "";
    }

    function validateNewPassword(value) {
        if (value.length === 0) {
            return "Le mot de passe est obligatoire.";
        }
        if (value.length < MIN_PASSWORD_LENGTH) {
            return "Le mot de passe doit contenir au moins " + MIN_PASSWORD_LENGTH + " caractères.";
        }
        return "";
    }

    function validateOptionalPhone(value) {
        var trimmed = value.trim();
        if (trimmed.length === 0) {
            return "";
        }
        if (!PHONE_REGEX.test(trimmed)) {
            return "Veuillez saisir un numéro de téléphone valide.";
        }
        return "";
    }
})();
