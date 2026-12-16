/**
 * AfricaLink-Social — Interactions UI (navigation, onglets, commentaires, recherche).
 */
(function () {
    "use strict";

    document.addEventListener("DOMContentLoaded", function () {
        initSidebarToggle();
        initUserDropdown();
        initAutoDismissAlerts();
        initComposerFocusTriggers();
        initComposerMedia();
        initEmojiPicker();
        initPostEditToggles();
        initCommentToggles();
        initSearchFilter();
        initProfileTabs();
        initProfileEditor();
        initAvatarUpload();
        initEventsTabs();
        initGroupsTabs();
    });

    function initSidebarToggle() {
        var btn = document.getElementById("sidebarToggle");
        var sidebar = document.getElementById("appSidebar");
        if (!btn || !sidebar) {
            return;
        }

        btn.addEventListener("click", function () {
            var isOpen = sidebar.classList.toggle("is-open");
            btn.setAttribute("aria-expanded", String(isOpen));
        });
    }

    function initUserDropdown() {
        var btn = document.getElementById("userMenuBtn");
        var dropdown = document.getElementById("userDropdown");
        if (!btn || !dropdown) {
            return;
        }

        btn.addEventListener("click", function (event) {
            event.stopPropagation();
            var hidden = dropdown.classList.toggle("is-hidden");
            btn.setAttribute("aria-expanded", String(!hidden));
        });

        document.addEventListener("click", function () {
            if (!dropdown.classList.contains("is-hidden")) {
                dropdown.classList.add("is-hidden");
                btn.setAttribute("aria-expanded", "false");
            }
        });
    }

    function initAutoDismissAlerts() {
        document.querySelectorAll(".alert-success").forEach(function (alertEl) {
            window.setTimeout(function () {
                alertEl.classList.add("alert-fade-out");
                window.setTimeout(function () {
                    alertEl.remove();
                }, 400);
            }, 3000);
        });
    }

    function initComposerFocusTriggers() {
        var input = document.getElementById("postContentInput");
        var card = document.getElementById("composerCard");
        var triggers = [
            document.getElementById("focusComposerBtn"),
            document.getElementById("storyAddBtn")
        ];
        if (!input) {
            return;
        }
        triggers.forEach(function (btn) {
            if (btn) {
                btn.addEventListener("click", function () {
                    if (card) {
                        card.scrollIntoView({ behavior: "smooth", block: "center" });
                    }
                    input.focus();
                });
            }
        });
    }

    function initComposerMedia() {
        var addBtn = document.getElementById("addMediaBtn");
        var fileInput = document.getElementById("postMediaInput");
        var previewBox = document.getElementById("composerMediaPreview");
        var previewImg = document.getElementById("composerPreviewImg");
        var fileChip = document.getElementById("composerFileChip");
        var removeBtn = document.getElementById("removeMediaBtn");
        if (!addBtn || !fileInput || !previewBox) {
            return;
        }

        addBtn.addEventListener("click", function () {
            fileInput.click();
        });

        fileInput.addEventListener("change", function () {
            var file = fileInput.files && fileInput.files[0];
            if (!file) {
                return;
            }
            previewBox.classList.remove("is-hidden");
            if (file.type && file.type.indexOf("image/") === 0) {
                var reader = new FileReader();
                reader.onload = function (e) {
                    if (previewImg) {
                        previewImg.src = String(e.target.result || "");
                        previewImg.classList.remove("is-hidden");
                    }
                    if (fileChip) {
                        fileChip.classList.add("is-hidden");
                    }
                };
                reader.readAsDataURL(file);
            } else {
                if (previewImg) {
                    previewImg.src = "";
                    previewImg.classList.add("is-hidden");
                }
                if (fileChip) {
                    var icon = file.type && file.type.indexOf("video/") === 0 ? "🎬 " : "📎 ";
                    fileChip.textContent = icon + file.name;
                    fileChip.classList.remove("is-hidden");
                }
            }
        });

        if (removeBtn) {
            removeBtn.addEventListener("click", function () {
                fileInput.value = "";
                previewBox.classList.add("is-hidden");
                if (previewImg) {
                    previewImg.src = "";
                    previewImg.classList.add("is-hidden");
                }
                if (fileChip) {
                    fileChip.textContent = "";
                    fileChip.classList.add("is-hidden");
                }
            });
        }
    }

    function initEmojiPicker() {
        var toggleBtn = document.getElementById("emojiToggleBtn");
        var picker = document.getElementById("emojiPicker");
        var input = document.getElementById("postContentInput");
        if (!toggleBtn || !picker || !input) {
            return;
        }

        toggleBtn.addEventListener("click", function (event) {
            event.stopPropagation();
            var hidden = picker.classList.toggle("is-hidden");
            toggleBtn.setAttribute("aria-expanded", String(!hidden));
        });

        picker.querySelectorAll(".emoji-btn").forEach(function (btn) {
            btn.addEventListener("click", function (event) {
                event.stopPropagation();
                var emoji = btn.textContent || "";
                var start = input.selectionStart || input.value.length;
                var end = input.selectionEnd || input.value.length;
                input.value = input.value.slice(0, start) + emoji + input.value.slice(end);
                input.focus();
                var nextPos = start + emoji.length;
                input.setSelectionRange(nextPos, nextPos);
            });
        });

        document.addEventListener("click", function () {
            if (!picker.classList.contains("is-hidden")) {
                picker.classList.add("is-hidden");
                toggleBtn.setAttribute("aria-expanded", "false");
            }
        });
    }

    function initPostEditToggles() {
        document.querySelectorAll(".edit-post-toggle-btn").forEach(function (btn) {
            btn.addEventListener("click", function () {
                var card = btn.closest(".post-card");
                var form = card ? card.querySelector(".post-edit-form") : null;
                if (!form) {
                    return;
                }
                form.classList.toggle("is-hidden");
                var textarea = form.querySelector("textarea");
                if (!form.classList.contains("is-hidden") && textarea) {
                    textarea.focus();
                }
            });
        });

        document.querySelectorAll(".cancel-edit-post-btn").forEach(function (btn) {
            btn.addEventListener("click", function () {
                var form = btn.closest(".post-edit-form");
                if (form) {
                    form.classList.add("is-hidden");
                }
            });
        });
    }

    function initCommentToggles() {
        document.querySelectorAll(".comment-toggle-btn").forEach(function (btn) {
            btn.addEventListener("click", function () {
                var card = btn.closest(".post-card");
                var form = card ? card.querySelector(".comment-form") : null;
                if (!form) {
                    return;
                }
                form.classList.toggle("is-hidden");
                var input = form.querySelector('input[type="text"]');
                if (!form.classList.contains("is-hidden") && input) {
                    input.focus();
                }
            });
        });
    }

    function initSearchFilter() {
        var searchInput = document.getElementById("feedSearchInput");
        if (!searchInput) {
            return;
        }

        searchInput.addEventListener("input", function () {
            var query = searchInput.value.trim().toLowerCase();
            var cards = document.querySelectorAll(".post-card, .event-row-card, .group-row-card");
            cards.forEach(function (card) {
                var haystack = (card.getAttribute("data-searchable") || "") + " " + card.textContent.toLowerCase();
                var matches = !query || haystack.indexOf(query) !== -1;
                card.classList.toggle("is-hidden", !matches);
            });
        });
    }

    function initProfileTabs() {
        var tabs = document.querySelectorAll(".profile-tab");
        if (tabs.length === 0) {
            return;
        }

        tabs.forEach(function (tab) {
            tab.addEventListener("click", function () {
                var target = tab.getAttribute("data-tab");
                tabs.forEach(function (btn) {
                    var active = btn === tab;
                    btn.classList.toggle("is-active", active);
                    btn.setAttribute("aria-selected", String(active));
                });
                document.querySelectorAll(".tab-panel").forEach(function (panel) {
                    panel.classList.toggle("is-hidden", panel.id !== "tab-" + target);
                });
            });
        });
    }

    function initProfileEditor() {
        var openBtn = document.getElementById("openEditProfileBtn");
        var closeBtn = document.getElementById("closeEditProfileBtn");
        var cancelBtn = document.getElementById("cancelEditProfileBtn");
        var card = document.getElementById("editProfileCard");
        if (!openBtn || !card) {
            return;
        }

        openBtn.addEventListener("click", function () {
            card.classList.remove("is-hidden");
            var firstInput = document.getElementById("editPrenom");
            if (firstInput) {
                firstInput.focus();
            }
        });

        [closeBtn, cancelBtn].forEach(function (btn) {
            if (btn) {
                btn.addEventListener("click", function () {
                    card.classList.add("is-hidden");
                });
            }
        });
    }

    function initAvatarUpload() {
        var triggerBtn = document.getElementById("triggerAvatarUpload");
        var fileInput = document.getElementById("avatarFileInput");
        var uploadForm = document.getElementById("avatarUploadForm");
        if (!triggerBtn || !fileInput || !uploadForm) {
            return;
        }

        triggerBtn.addEventListener("click", function () {
            fileInput.click();
        });

        fileInput.addEventListener("change", function () {
            if (fileInput.files && fileInput.files.length > 0) {
                uploadForm.submit();
            }
        });
    }

    function initEventsTabs() {
        var eventsList = document.getElementById("eventsCardsList");
        var tabs = document.querySelectorAll("[data-events-filter]");
        var emptyState = document.getElementById("emptyEventsState");
        if (!eventsList || tabs.length === 0) {
            return;
        }

        function applyFilter(filter) {
            var visible = 0;
            eventsList.querySelectorAll(".event-row-card").forEach(function (card) {
                var status = card.getAttribute("data-status") || "upcoming";
                var isReg = card.getAttribute("data-registered") === "true";
                var show = (filter === "upcoming" && status === "upcoming")
                    || (filter === "registered" && isReg)
                    || (filter === "past" && status === "past");
                card.classList.toggle("is-hidden", !show);
                if (show) {
                    visible += 1;
                }
            });
            if (emptyState) {
                emptyState.classList.toggle("is-hidden", visible > 0);
            }
        }

        tabs.forEach(function (tab) {
            tab.addEventListener("click", function () {
                var filter = tab.getAttribute("data-events-filter") || "upcoming";
                tabs.forEach(function (btn) {
                    var active = btn === tab;
                    btn.classList.toggle("is-active", active);
                    btn.setAttribute("aria-selected", String(active));
                });
                applyFilter(filter);
            });
        });

        applyFilter("upcoming");
    }

    function initGroupsTabs() {
        var groupsList = document.getElementById("groupsCardsList");
        var tabs = document.querySelectorAll("[data-groups-filter]");
        var emptyState = document.getElementById("emptyGroupsState");
        if (!groupsList || tabs.length === 0) {
            return;
        }

        function applyFilter(filter) {
            var visible = 0;
            groupsList.querySelectorAll(".group-row-card").forEach(function (card) {
                var isMember = card.getAttribute("data-member") === "true";
                var show = filter === "all" || isMember;
                card.classList.toggle("is-hidden", !show);
                if (show) {
                    visible += 1;
                }
            });
            if (emptyState) {
                emptyState.classList.toggle("is-hidden", visible > 0);
            }
        }

        tabs.forEach(function (tab) {
            tab.addEventListener("click", function () {
                var filter = tab.getAttribute("data-groups-filter") || "all";
                tabs.forEach(function (btn) {
                    var active = btn === tab;
                    btn.classList.toggle("is-active", active);
                    btn.setAttribute("aria-selected", String(active));
                });
                applyFilter(filter);
            });
        });
    }
})();
