/* ==========================================================================
   NEXORA CRM — Liquid Glass Interactions, Command Search & Accessibility
   ========================================================================== */
(function () {
  "use strict";

  var THEME_KEY = "nexora-theme-mode";
  var RECENT_SEARCH_KEY = "nexora-recent-commands";
  var CONTEXT = window.__NEXORA_CTX || "";

  function getTheme() {
    var saved = localStorage.getItem(THEME_KEY);
    return saved === "dark" || saved === "light" ? saved : "light";
  }

  function applyTheme(theme) {
    document.documentElement.setAttribute("data-theme", theme);
    localStorage.setItem(THEME_KEY, theme);
    document.querySelectorAll("[data-theme-label]").forEach(function (el) {
      el.textContent = theme === "dark" ? "Light" : "Dark";
    });
  }

  function showToast(message) {
    var stack = document.getElementById("toastStack");
    if (!stack || !message) {
      return;
    }
    var item = document.createElement("div");
    item.className = "toast-item";
    item.textContent = message;
    stack.appendChild(item);
    setTimeout(function () {
      item.style.opacity = "0";
      setTimeout(function () {
        if (item.parentNode) {
          item.parentNode.removeChild(item);
        }
      }, 220);
    }, 3200);
  }

  function initThemeToggle() {
    applyTheme(getTheme());
    document.querySelectorAll("[data-theme-toggle]").forEach(function (btn) {
      btn.addEventListener("click", function () {
        var next = getTheme() === "dark" ? "light" : "dark";
        applyTheme(next);
        showToast("Switched to " + (next === "dark" ? "Obsidian Dark" : "Liquid Light") + " appearance");
      });
    });
  }

  function initMobileSidebar() {
    var btn = document.getElementById("mobileMenuBtn");
    var sidebar = document.getElementById("crmSidebar");
    var backdrop = document.getElementById("sidebarBackdrop");
    if (!btn || !sidebar || !backdrop) {
      return;
    }
    function setOpen(open) {
      sidebar.classList.toggle("open", open);
      backdrop.classList.toggle("open", open);
      btn.setAttribute("aria-expanded", open ? "true" : "false");
    }
    btn.addEventListener("click", function () {
      setOpen(!sidebar.classList.contains("open"));
    });
    backdrop.addEventListener("click", function () {
      setOpen(false);
    });
    document.addEventListener("keydown", function (e) {
      if (e.key === "Escape") {
        setOpen(false);
      }
    });
  }

  function initCounters() {
    var reduced = window.matchMedia && window.matchMedia("(prefers-reduced-motion: reduce)").matches;
    document.querySelectorAll("[data-count-target]").forEach(function (el) {
      var target = parseInt(el.getAttribute("data-count-target"), 10);
      if (isNaN(target)) {
        return;
      }
      if (reduced || target <= 0) {
        el.textContent = String(target);
        return;
      }
      var duration = 420;
      var start = performance.now();
      function tick(now) {
        var progress = Math.min(1, (now - start) / duration);
        var eased = 1 - Math.pow(1 - progress, 3);
        el.textContent = String(Math.round(target * eased));
        if (progress < 1) {
          requestAnimationFrame(tick);
        } else {
          el.textContent = String(target);
        }
      }
      requestAnimationFrame(tick);
    });
  }

  function initConfirmModal() {
    var modal = document.getElementById("confirmModal");
    if (!modal) {
      return;
    }
    var titleEl = document.getElementById("confirmModalTitle");
    var msgEl = document.getElementById("confirmModalMessage");
    var cancelBtn = document.getElementById("confirmModalCancel");
    var acceptBtn = document.getElementById("confirmModalAccept");
    var activeForm = null;

    function close() {
      modal.classList.remove("open");
      modal.setAttribute("aria-hidden", "true");
      activeForm = null;
    }

    document.addEventListener("submit", function (e) {
      var form = e.target;
      if (!form || !form.matches("form[data-confirm-message]")) {
        return;
      }
      if (form.getAttribute("data-confirmed") === "true") {
        return;
      }
      e.preventDefault();
      activeForm = form;
      titleEl.textContent = form.getAttribute("data-confirm-title") || "Confirm Action";
      msgEl.textContent = form.getAttribute("data-confirm-message") || "Are you sure?";
      acceptBtn.textContent = form.getAttribute("data-confirm-label") || "Confirm";
      acceptBtn.className = form.getAttribute("data-confirm-tone") === "primary"
        ? "btn btn-primary"
        : "btn btn-danger";
      modal.classList.add("open");
      modal.setAttribute("aria-hidden", "false");
      acceptBtn.focus();
    });

    cancelBtn.addEventListener("click", close);
    modal.addEventListener("click", function (e) {
      if (e.target === modal) {
        close();
      }
    });
    acceptBtn.addEventListener("click", function () {
      if (activeForm) {
        var f = activeForm;
        f.setAttribute("data-confirmed", "true");
        close();
        f.submit();
      }
    });
    document.addEventListener("keydown", function (e) {
      if (e.key === "Escape" && modal.classList.contains("open")) {
        close();
      }
    });
  }

  function initPasswordToggles() {
    document.querySelectorAll("[data-toggle-password]").forEach(function (btn) {
      btn.addEventListener("click", function () {
        var id = btn.getAttribute("data-toggle-password");
        var input = document.getElementById(id);
        if (!input) {
          return;
        }
        var isHidden = input.getAttribute("type") === "password";
        input.setAttribute("type", isHidden ? "text" : "password");
        btn.setAttribute("aria-label", isHidden ? "Hide password" : "Show password");
      });
    });
  }

  function initAlerts() {
    document.querySelectorAll(".alert .alert-close").forEach(function (btn) {
      btn.addEventListener("click", function () {
        var alert = btn.closest(".alert");
        if (alert && alert.parentNode) {
          alert.parentNode.removeChild(alert);
        }
      });
    });
    document.querySelectorAll(".alert[data-auto-dismiss]").forEach(function (alert) {
      setTimeout(function () {
        if (alert && alert.parentNode) {
          alert.parentNode.removeChild(alert);
        }
      }, 6500);
    });
  }

  function initLoadingStates() {
    document.querySelectorAll("form").forEach(function (form) {
      form.addEventListener("submit", function () {
        if (form.hasAttribute("data-confirm-message") && form.getAttribute("data-confirmed") !== "true") {
          return;
        }
        var submitBtn = form.querySelector("button[type='submit']");
        if (submitBtn && !submitBtn.classList.contains("btn-icon")) {
          submitBtn.classList.add("is-loading");
        }
      });
    });
  }

  function initBulkSelection() {
    var selectAll = document.getElementById("selectAllCustomers");
    var bar = document.getElementById("bulkActionBar");
    var countLabel = document.getElementById("bulkSelectedCount");
    var hiddenContainer = document.getElementById("bulkSelectedInputs");
    if (!bar || !hiddenContainer) {
      return;
    }

    function sync() {
      var checked = Array.prototype.slice.call(document.querySelectorAll(".customer-select-cb:checked"));
      var uniqueIds = [];
      checked.forEach(function (cb) {
        if (uniqueIds.indexOf(cb.value) === -1) {
          uniqueIds.push(cb.value);
        }
      });
      bar.classList.toggle("visible", uniqueIds.length > 0);
      if (countLabel) {
        countLabel.textContent = String(uniqueIds.length);
      }
      hiddenContainer.innerHTML = "";
      uniqueIds.forEach(function (id) {
        var input = document.createElement("input");
        input.type = "hidden";
        input.name = "customerIds";
        input.value = id;
        hiddenContainer.appendChild(input);
      });
    }

    if (selectAll) {
      selectAll.addEventListener("change", function () {
        document.querySelectorAll(".customer-select-cb").forEach(function (cb) {
          cb.checked = selectAll.checked;
        });
        sync();
      });
    }
    document.querySelectorAll(".customer-select-cb").forEach(function (cb) {
      cb.addEventListener("change", sync);
    });
  }

  function initCsvDropzone() {
    var zone = document.getElementById("csvDropzone");
    var fileInput = document.getElementById("csvFileInput");
    var label = document.getElementById("csvSelectedFile");
    var textarea = document.getElementById("rawCsvInput");
    if (!zone || !fileInput) {
      return;
    }
    zone.addEventListener("click", function () {
      fileInput.click();
    });
    function handleFiles(files) {
      if (!files || !files.length) {
        return;
      }
      var f = files[0];
      if (label) {
        label.textContent = "Loaded file: " + f.name + " (" + Math.max(1, Math.round(f.size / 1024)) + " KB)";
      }
      var reader = new FileReader();
      reader.onload = function (ev) {
        if (textarea && ev.target && typeof ev.target.result === "string") {
          textarea.value = ev.target.result;
          showToast("CSV loaded into preview editor.");
        }
      };
      reader.readAsText(f);
    }
    fileInput.addEventListener("change", function () {
      handleFiles(fileInput.files);
    });
    zone.addEventListener("dragover", function (e) {
      e.preventDefault();
      zone.classList.add("is-dragover");
    });
    zone.addEventListener("dragleave", function () {
      zone.classList.remove("is-dragover");
    });
    zone.addEventListener("drop", function (e) {
      e.preventDefault();
      zone.classList.remove("is-dragover");
      if (e.dataTransfer && e.dataTransfer.files) {
        fileInput.files = e.dataTransfer.files;
        handleFiles(e.dataTransfer.files);
      }
    });
  }

  function initCommandPalette() {
    var modal = document.getElementById("commandPaletteModal");
    var input = document.getElementById("commandPaletteInput");
    var resultsEl = document.getElementById("commandResultsContainer");
    var closeBtn = document.getElementById("commandCloseBtn");
    if (!modal || !input || !resultsEl) {
      return;
    }
    var role = modal.getAttribute("data-portal-role") || "public";
    if (role === "public") {
      return;
    }

    var adminActions = [
      { label: "Go to Dashboard", sub: "Analytics, KPIs & Insights", url: CONTEXT + "/dashboard" },
      { label: "Open Customer Directory", sub: "Search, filter, segment & bulk actions", url: CONTEXT + "/customers" },
      { label: "Add New Customer", sub: "Create customer account", url: CONTEXT + "/customers/new" },
      { label: "Import Customers (CSV)", sub: "Validate & bulk import records", url: CONTEXT + "/customers/import" },
      { label: "Intelligent Automations", sub: "Rule-based triggers & execution logs", url: CONTEXT + "/automations" },
      { label: "Settings & Diagnostics", sub: "Profile, password & MySQL status", url: CONTEXT + "/settings" }
    ];
    var customerActions = [
      { label: "Account Overview", sub: "Membership summary & activity", url: CONTEXT + "/customer/dashboard" },
      { label: "My Profile & Security", sub: "Edit contact info & password", url: CONTEXT + "/customer/profile" }
    ];

    var activeIdx = 0;
    var currentItems = [];
    var searchTimer = null;

    function getRecent() {
      try {
        return JSON.parse(localStorage.getItem(RECENT_SEARCH_KEY) || "[]");
      } catch (e) {
        return [];
      }
    }

    function saveRecent(label, url) {
      var list = getRecent().filter(function (i) { return i.url !== url; });
      list.unshift({ label: label, url: url });
      localStorage.setItem(RECENT_SEARCH_KEY, JSON.stringify(list.slice(0, 4)));
    }

    function render(sections) {
      resultsEl.innerHTML = "";
      currentItems = [];
      sections.forEach(function (sec) {
        if (!sec.items || !sec.items.length) {
          return;
        }
        var title = document.createElement("div");
        title.className = "command-section-title";
        title.textContent = sec.title;
        resultsEl.appendChild(title);
        sec.items.forEach(function (item) {
          var idx = currentItems.length;
          currentItems.push(item);
          var btn = document.createElement("button");
          btn.type = "button";
          btn.className = "command-item" + (idx === 0 ? " active" : "");
          btn.setAttribute("role", "option");

          var left = document.createElement("div");
          var strong = document.createElement("div");
          strong.style.fontWeight = "600";
          strong.textContent = item.label;
          var sub = document.createElement("div");
          sub.className = "command-item-sub";
          sub.textContent = item.sub || "";
          left.appendChild(strong);
          left.appendChild(sub);
          btn.appendChild(left);

          if (item.badge) {
            var badge = document.createElement("span");
            badge.className = "badge " + (item.badge === "ACTIVE" ? "badge-active" : "badge-neutral");
            badge.textContent = item.badge;
            btn.appendChild(badge);
          }

          btn.addEventListener("click", function () {
            if (item.action) {
              item.action();
            } else if (item.url) {
              saveRecent(item.label, item.url);
              window.location.href = item.url;
            }
          });
          resultsEl.appendChild(btn);
        });
      });

      if (!currentItems.length) {
        var empty = document.createElement("div");
        empty.className = "empty-state";
        empty.style.padding = "24px 12px";
        empty.textContent = "No matching commands or customer records.";
        resultsEl.appendChild(empty);
      }
      activeIdx = 0;
    }

    function filterAndShow(q) {
      var query = (q || "").trim().toLowerCase();
      var baseActions = (role === "admin" ? adminActions : customerActions).concat([
        {
          label: "Toggle Light / Dark Theme",
          sub: "Switch visual appearance instantly",
          action: function () {
            var next = getTheme() === "dark" ? "light" : "dark";
            applyTheme(next);
            close();
            showToast("Appearance switched to " + next);
          }
        }
      ]);

      var filteredNav = baseActions.filter(function (a) {
        return !query || a.label.toLowerCase().indexOf(query) !== -1 || a.sub.toLowerCase().indexOf(query) !== -1;
      });

      if (role !== "admin" || !query) {
        var sections = [];
        if (!query && getRecent().length && role === "admin") {
          sections.push({
            title: "Recent Searches",
            items: getRecent().map(function (r) {
              return { label: r.label, sub: "Recently opened", url: r.url };
            })
          });
        }
        sections.push({ title: "Quick Navigation", items: filteredNav });
        render(sections);
        return;
      }

      fetch(CONTEXT + "/api/search?q=" + encodeURIComponent(query), {
        headers: { "Accept": "application/json" }
      })
        .then(function (r) { return r.json(); })
        .then(function (data) {
          var customerItems = (data.items || []).map(function (c) {
            return {
              label: c.name + " (" + c.code + ")",
              sub: c.email + " · " + c.mobile + (c.company ? " · " + c.company : ""),
              badge: c.status,
              url: CONTEXT + "/customers/view?id=" + c.id
            };
          });
          render([
            { title: "Customers", items: customerItems },
            { title: "Quick Navigation", items: filteredNav }
          ]);
        })
        .catch(function () {
          render([{ title: "Quick Navigation", items: filteredNav }]);
        });
    }

    function open() {
      modal.classList.add("open");
      modal.setAttribute("aria-hidden", "false");
      input.value = "";
      filterAndShow("");
      setTimeout(function () { input.focus(); }, 20);
    }

    function close() {
      modal.classList.remove("open");
      modal.setAttribute("aria-hidden", "true");
    }

    document.querySelectorAll("[data-open-command]").forEach(function (btn) {
      btn.addEventListener("click", open);
    });
    if (closeBtn) {
      closeBtn.addEventListener("click", close);
    }
    modal.addEventListener("click", function (e) {
      if (e.target === modal) {
        close();
      }
    });

    input.addEventListener("input", function () {
      clearTimeout(searchTimer);
      searchTimer = setTimeout(function () {
        filterAndShow(input.value);
      }, 140);
    });

    document.addEventListener("keydown", function (e) {
      if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === "k") {
        e.preventDefault();
        if (modal.classList.contains("open")) {
          close();
        } else {
          open();
        }
        return;
      }
      if (!modal.classList.contains("open")) {
        return;
      }
      if (e.key === "Escape") {
        close();
      } else if (e.key === "ArrowDown" && currentItems.length) {
        e.preventDefault();
        activeIdx = (activeIdx + 1) % currentItems.length;
        updateActiveHighlight();
      } else if (e.key === "ArrowUp" && currentItems.length) {
        e.preventDefault();
        activeIdx = (activeIdx - 1 + currentItems.length) % currentItems.length;
        updateActiveHighlight();
      } else if (e.key === "Enter" && currentItems[activeIdx]) {
        e.preventDefault();
        var item = currentItems[activeIdx];
        if (item.action) {
          item.action();
        } else if (item.url) {
          saveRecent(item.label, item.url);
          window.location.href = item.url;
        }
      }
    });

    function updateActiveHighlight() {
      var nodes = resultsEl.querySelectorAll(".command-item");
      nodes.forEach(function (node, idx) {
        node.classList.toggle("active", idx === activeIdx);
      });
    }
  }

  function initCopyButtons() {
    document.querySelectorAll("[data-copy-text]").forEach(function (btn) {
      btn.addEventListener("click", function () {
        var text = btn.getAttribute("data-copy-text");
        if (!text || !navigator.clipboard) {
          return;
        }
        navigator.clipboard.writeText(text).then(function () {
          showToast("Copied: " + text);
        }).catch(function () {
          showToast("Copy unavailable in this context");
        });
      });
    });
  }

  function initPasswordStrength() {
    document.querySelectorAll("[data-strength-target]").forEach(function (input) {
      var barId = input.getAttribute("data-strength-target");
      var labelId = input.getAttribute("data-strength-label");
      var bar = document.getElementById(barId);
      var label = document.getElementById(labelId);
      if (!bar || !label) {
        return;
      }
      input.addEventListener("input", function () {
        var val = input.value || "";
        var score = 0;
        if (val.length >= 8) { score += 1; }
        if (/[A-Z]/.test(val) && /[a-z]/.test(val)) { score += 1; }
        if (/[0-9]/.test(val)) { score += 1; }
        if (/[^A-Za-z0-9]/.test(val)) { score += 1; }
        var pct = val.length === 0 ? 0 : Math.max(20, score * 25);
        bar.style.width = pct + "%";
        if (score <= 1) {
          bar.style.backgroundColor = "#DC2626";
          label.textContent = val.length ? "Weak" : "Enter 8+ chars";
        } else if (score <= 2) {
          bar.style.backgroundColor = "#D97706";
          label.textContent = "Fair";
        } else {
          bar.style.backgroundColor = "#0D9488";
          label.textContent = "Strong";
        }
      });
    });
  }

  document.addEventListener("DOMContentLoaded", function () {
    initThemeToggle();
    initMobileSidebar();
    initCounters();
    initConfirmModal();
    initPasswordToggles();
    initAlerts();
    initLoadingStates();
    initBulkSelection();
    initCsvDropzone();
    initCommandPalette();
    initCopyButtons();
    initPasswordStrength();
  });
})();
