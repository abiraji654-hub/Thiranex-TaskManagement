/* =====================================================================
   TaskFlow - Client-Side Interactions
   Thiranex Internship Task 2
   ===================================================================== */

document.addEventListener("DOMContentLoaded", () => {
    initGreeting();
    initMobileSidebar();
    initPasswordToggles();
    initDismissibleAlerts();
    initModals();
    initDeleteConfirmation();
    initCharCounters();
    initAutoFilterSelects();
});

/* Dynamic greeting based on local browser time */
function initGreeting() {
    const el = document.getElementById("greeting-text");
    if (!el) return;
    const firstName = el.dataset.name || "there";
    const hour = new Date().getHours();
    let greeting = "Good evening";
    if (hour < 12) {
        greeting = "Good morning";
    } else if (hour < 17) {
        greeting = "Good afternoon";
    }
    el.textContent = `${greeting}, ${firstName}`;
}

/* Mobile sidebar drawer */
function initMobileSidebar() {
    const menuBtn = document.getElementById("mobile-menu-btn");
    const sidebar = document.getElementById("app-sidebar");
    const backdrop = document.getElementById("sidebar-backdrop");
    if (!menuBtn || !sidebar || !backdrop) return;

    const closeSidebar = () => {
        sidebar.classList.remove("is-open");
        backdrop.classList.remove("is-open");
    };

    menuBtn.addEventListener("click", () => {
        sidebar.classList.toggle("is-open");
        backdrop.classList.toggle("is-open");
    });

    backdrop.addEventListener("click", closeSidebar);

    document.addEventListener("keydown", (event) => {
        if (event.key === "Escape") {
            closeSidebar();
        }
    });
}

/* Show / hide password inputs on login & registration forms */
function initPasswordToggles() {
    document.querySelectorAll("[data-toggle-password]").forEach((btn) => {
        btn.addEventListener("click", () => {
            const targetId = btn.getAttribute("data-toggle-password");
            const input = document.getElementById(targetId);
            if (!input) return;
            const isPassword = input.type === "password";
            input.type = isPassword ? "text" : "password";
            btn.setAttribute("aria-label", isPassword ? "Hide password" : "Show password");
            btn.setAttribute("title", isPassword ? "Hide password" : "Show password");
        });
    });
}

/* Auto-dismiss success/info flash alerts after 4.5 seconds */
function initDismissibleAlerts() {
    document.querySelectorAll(".alert").forEach((alert) => {
        const closeBtn = alert.querySelector(".alert-close");
        const dismiss = () => {
            alert.classList.add("is-hiding");
            setTimeout(() => alert.remove(), 320);
        };

        if (closeBtn) {
            closeBtn.addEventListener("click", dismiss);
        }

        if (alert.dataset.autoDismiss === "true") {
            setTimeout(dismiss, 4500);
        }
    });
}

/* Reusable modal open/close behavior */
function initModals() {
    document.querySelectorAll("[data-open-modal]").forEach((trigger) => {
        trigger.addEventListener("click", () => {
            const modalId = trigger.getAttribute("data-open-modal");
            openModal(modalId);
        });
    });

    document.querySelectorAll("[data-close-modal]").forEach((btn) => {
        btn.addEventListener("click", () => {
            const overlay = btn.closest(".modal-overlay");
            if (overlay) closeModal(overlay);
        });
    });

    document.querySelectorAll(".modal-overlay").forEach((overlay) => {
        overlay.addEventListener("click", (event) => {
            if (event.target === overlay) {
                closeModal(overlay);
            }
        });
    });

    document.addEventListener("keydown", (event) => {
        if (event.key === "Escape") {
            document.querySelectorAll(".modal-overlay.is-open").forEach(closeModal);
        }
    });
}

function openModal(modalId) {
    const overlay = document.getElementById(modalId);
    if (!overlay) return;
    overlay.classList.add("is-open");
    const firstInput = overlay.querySelector("input:not([type='hidden']), textarea, select");
    if (firstInput) {
        setTimeout(() => firstInput.focus(), 60);
    }
}

function closeModal(overlay) {
    overlay.classList.remove("is-open");
}

/* Custom confirmation modal for deleting tasks */
function initDeleteConfirmation() {
    const deleteModal = document.getElementById("delete-modal");
    const deleteForm = document.getElementById("delete-task-form");
    const taskNameEl = document.getElementById("delete-task-title");
    if (!deleteModal || !deleteForm) return;

    document.querySelectorAll("[data-delete-url]").forEach((btn) => {
        btn.addEventListener("click", () => {
            const url = btn.getAttribute("data-delete-url");
            const title = btn.getAttribute("data-task-title") || "this task";
            deleteForm.setAttribute("action", url);
            if (taskNameEl) {
                taskNameEl.textContent = title;
            }
            openModal("delete-modal");
        });
    });
}

/* Character counter for task description textareas */
function initCharCounters() {
    document.querySelectorAll("[data-char-counter]").forEach((field) => {
        const counterId = field.getAttribute("data-char-counter");
        const max = field.getAttribute("maxlength") || 1000;
        const counter = document.getElementById(counterId);
        if (!counter) return;

        const update = () => {
            counter.textContent = `${field.value.length} / ${max}`;
        };

        field.addEventListener("input", update);
        update();
    });
}

/* Automatically submit dashboard filter form when dropdown values change */
function initAutoFilterSelects() {
    document.querySelectorAll("[data-auto-submit]").forEach((select) => {
        select.addEventListener("change", () => {
            if (select.form) {
                select.form.submit();
            }
        });
    });
}
