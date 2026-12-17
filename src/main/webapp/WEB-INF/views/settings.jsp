<%@ include file="/WEB-INF/views/layout/head.jspf" %>
<body>
<div class="portal-shell">
  <%@ include file="/WEB-INF/views/layout/sidebar.jspf" %>

  <main class="portal-main">
    <%@ include file="/WEB-INF/views/layout/topbar.jspf" %>

    <div class="portal-content">
      <%@ include file="/WEB-INF/views/layout/flash.jspf" %>

      <c:if test="${not empty errorMessage}">
        <div class="alert alert-danger" role="alert">
          <span><c:out value="${errorMessage}"/></span>
        </div>
      </c:if>

      <div class="grid-2" style="margin-bottom: 20px;">
        <!-- Admin Profile Card -->
        <section class="card">
          <div class="card-header">
            <div>
              <h2 class="card-title">Administrator Profile</h2>
              <p class="card-subtitle">Manage your administrator display name and email</p>
            </div>
            <span class="code-pill"><c:out value="${sessionScope.loggedInAdmin.role}"/></span>
          </div>
          <div class="card-pad">
            <form action="${pageContext.request.contextPath}/settings" method="post" class="auth-form">
              <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
              <input type="hidden" name="action" value="updateProfile">

              <div class="form-group">
                <label class="form-label" for="adminUsername">Username</label>
                <input id="adminUsername" type="text" class="form-control"
                       value="<c:out value='${sessionScope.loggedInAdmin.username}'/>" disabled>
              </div>

              <div class="form-group">
                <label class="form-label" for="adminFullName">Full Name</label>
                <input id="adminFullName" name="fullName" type="text"
                       class="form-control ${not empty fieldErrors['fullName'] ? 'is-invalid' : ''}"
                       value="<c:out value='${sessionScope.loggedInAdmin.fullName}'/>" required maxlength="120">
                <c:if test="${not empty fieldErrors['fullName']}">
                  <span class="field-error"><c:out value="${fieldErrors['fullName']}"/></span>
                </c:if>
              </div>

              <div class="form-group">
                <label class="form-label" for="adminEmail">Email Address</label>
                <input id="adminEmail" name="email" type="email"
                       class="form-control ${not empty fieldErrors['email'] ? 'is-invalid' : ''}"
                       value="<c:out value='${sessionScope.loggedInAdmin.email}'/>" required maxlength="150">
                <c:if test="${not empty fieldErrors['email']}">
                  <span class="field-error"><c:out value="${fieldErrors['email']}"/></span>
                </c:if>
              </div>

              <button type="submit" class="btn btn-primary" style="align-self: flex-start;">Save Admin Profile</button>
            </form>
          </div>
        </section>

        <!-- Change Password Card -->
        <section class="card">
          <div class="card-header">
            <div>
              <h2 class="card-title">Password &amp; Security</h2>
              <p class="card-subtitle">Update your PBKDF2-SHA256 administrator password</p>
            </div>
          </div>
          <div class="card-pad">
            <form action="${pageContext.request.contextPath}/settings" method="post" class="auth-form">
              <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
              <input type="hidden" name="action" value="changePassword">

              <div class="form-group">
                <label class="form-label" for="currentPassword">Current Password</label>
                <div class="input-wrap">
                  <input id="currentPassword" name="currentPassword" type="password" class="form-control" required>
                  <button type="button" class="password-toggle" data-toggle-password="currentPassword" aria-label="Show password">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="16" height="16">
                      <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/>
                    </svg>
                  </button>
                </div>
              </div>

              <div class="form-group">
                <label class="form-label" for="newPassword">New Password (min. 8 characters)</label>
                <div class="input-wrap">
                  <input id="newPassword" name="newPassword" type="password" class="form-control"
                         data-strength-target="adminStrengthBar" data-strength-label="adminStrengthLabel" required minlength="8">
                  <button type="button" class="password-toggle" data-toggle-password="newPassword" aria-label="Show password">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="16" height="16">
                      <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/>
                    </svg>
                  </button>
                </div>
                <div class="strength-meter">
                  <div class="strength-track"><div id="adminStrengthBar" class="strength-bar"></div></div>
                  <span id="adminStrengthLabel">Enter 8+ chars</span>
                </div>
              </div>

              <div class="form-group">
                <label class="form-label" for="confirmPassword">Confirm New Password</label>
                <div class="input-wrap">
                  <input id="confirmPassword" name="confirmPassword" type="password" class="form-control" required minlength="8">
                  <button type="button" class="password-toggle" data-toggle-password="confirmPassword" aria-label="Show password">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="16" height="16">
                      <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/>
                    </svg>
                  </button>
                </div>
              </div>

              <button type="submit" class="btn btn-primary" style="align-self: flex-start;">Update Password</button>
            </form>
          </div>
        </section>
      </div>

      <div class="grid-2">
        <!-- Application Settings Card -->
        <section class="card">
          <div class="card-header">
            <div>
              <h2 class="card-title">Application Settings</h2>
              <p class="card-subtitle">Portal behavior and pagination defaults persisted in MySQL</p>
            </div>
          </div>
          <div class="card-pad">
            <form action="${pageContext.request.contextPath}/settings" method="post">
              <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
              <input type="hidden" name="action" value="updateAppSettings">

              <div class="form-grid">
                <div class="form-group">
                  <label class="form-label" for="companyName">Workspace Name</label>
                  <input id="companyName" name="companyName" type="text"
                         class="form-control ${not empty fieldErrors['companyName'] ? 'is-invalid' : ''}"
                         value="<c:out value='${appSettings["company_name"]}'/>" required maxlength="80">
                  <c:if test="${not empty fieldErrors['companyName']}">
                    <span class="field-error"><c:out value="${fieldErrors['companyName']}"/></span>
                  </c:if>
                </div>

                <div class="form-group">
                  <label class="form-label" for="supportEmail">Support Email</label>
                  <input id="supportEmail" name="supportEmail" type="email"
                         class="form-control ${not empty fieldErrors['supportEmail'] ? 'is-invalid' : ''}"
                         value="<c:out value='${appSettings["support_email"]}'/>" required maxlength="150">
                  <c:if test="${not empty fieldErrors['supportEmail']}">
                    <span class="field-error"><c:out value="${fieldErrors['supportEmail']}"/></span>
                  </c:if>
                </div>

                <div class="form-group">
                  <label class="form-label" for="defaultPageSize">Default Customer Table Page Size</label>
                  <select id="defaultPageSize" name="defaultPageSize" class="form-control">
                    <option value="5" ${appSettings['default_page_size'] eq '5' ? 'selected' : ''}>5 rows</option>
                    <option value="8" ${appSettings['default_page_size'] eq '8' ? 'selected' : ''}>8 rows</option>
                    <option value="15" ${appSettings['default_page_size'] eq '15' ? 'selected' : ''}>15 rows</option>
                    <option value="25" ${appSettings['default_page_size'] eq '25' ? 'selected' : ''}>25 rows</option>
                  </select>
                </div>

                <div class="form-group" style="justify-content: flex-end;">
                  <label class="form-label">Customer Self-Registration</label>
                  <label style="display: inline-flex; align-items: center; gap: 8px; height: 41px; font-size: 13px;">
                    <input type="checkbox" name="allowRegistration" value="true"
                           ${appSettings['allow_customer_registration'] ne 'false' ? 'checked' : ''}>
                    <span>Allow registration at <code>/register</code></span>
                  </label>
                </div>
              </div>

              <div class="form-actions">
                <button type="submit" class="btn btn-primary">Save Application Settings</button>
              </div>
            </form>
          </div>
        </section>

        <!-- Environment & Database Health Card -->
        <section class="card">
          <div class="card-header">
            <div>
              <h2 class="card-title">Environment &amp; Database</h2>
              <p class="card-subtitle">Active JDBC &amp; session diagnostics</p>
            </div>
            <span class="badge ${dbConnected ? 'badge-active' : 'badge-inactive'}">
              <span class="badge-dot"></span>
              ${dbConnected ? 'ONLINE' : 'OFFLINE'}
            </span>
          </div>
          <div class="card-pad">
            <div class="detail-grid">
              <div>
                <div class="detail-item-label">Connection Status</div>
                <div class="detail-item-value"><c:out value="${dbStatusMessage}"/></div>
              </div>
              <div>
                <div class="detail-item-label">MySQL Endpoint</div>
                <div class="detail-item-value"><span class="code-pill"><c:out value="${dbHost}:${dbPort}/${dbName}"/></span></div>
              </div>
              <div>
                <div class="detail-item-label">Database User</div>
                <div class="detail-item-value"><span class="code-pill"><c:out value="${dbUser}"/></span></div>
              </div>
              <div>
                <div class="detail-item-label">Last Admin Login</div>
                <div class="detail-item-value"><c:out value="${sessionScope.loggedInAdmin.formattedLastLogin}"/></div>
              </div>
            </div>
          </div>
        </section>
      </div>
    </div>

    <%@ include file="/WEB-INF/views/layout/footer.jspf" %>
  </main>
</div>
