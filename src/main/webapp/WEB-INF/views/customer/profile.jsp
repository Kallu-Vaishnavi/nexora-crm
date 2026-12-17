<%@ include file="/WEB-INF/views/layout/head.jspf" %>
<body>
<div class="portal-shell">
  <%@ include file="/WEB-INF/views/layout/customer_sidebar.jspf" %>

  <main class="portal-main">
    <%@ include file="/WEB-INF/views/layout/customer_topbar.jspf" %>

    <div class="portal-content">
      <%@ include file="/WEB-INF/views/layout/flash.jspf" %>

      <div class="dashboard-bento">
        <section class="card">
          <div class="card-header">
            <div>
              <h2 class="card-title">Personal Information</h2>
              <p class="card-subtitle">
                Customer Code: <span class="code-pill"><c:out value="${customer.customerCode}"/></span>
                &middot; Registered <c:out value="${customer.formattedCreatedDate}"/>
              </p>
            </div>
            <span class="badge ${customer.activeStatus ? 'badge-active' : 'badge-inactive'}">
              <span class="badge-dot"></span><c:out value="${customer.status}"/>
            </span>
          </div>

          <div class="card-pad">
            <c:if test="${not empty errorMessage}">
              <div class="alert alert-danger" role="alert">
                <span><c:out value="${errorMessage}"/></span>
              </div>
            </c:if>

            <form action="${pageContext.request.contextPath}/customer/profile" method="post" novalidate>
              <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

              <div class="form-grid">
                <div class="form-group">
                  <label class="form-label" for="fullName">Full Name *</label>
                  <input id="fullName" name="fullName" type="text"
                         class="form-control ${not empty fieldErrors['fullName'] ? 'is-invalid' : ''}"
                         value="<c:out value='${customer.fullName}'/>" required maxlength="120">
                  <c:if test="${not empty fieldErrors['fullName']}">
                    <span class="field-error"><c:out value="${fieldErrors['fullName']}"/></span>
                  </c:if>
                </div>

                <div class="form-group">
                  <label class="form-label" for="email">Email Address *</label>
                  <input id="email" name="email" type="email"
                         class="form-control ${not empty fieldErrors['email'] ? 'is-invalid' : ''}"
                         value="<c:out value='${customer.email}'/>" required maxlength="150">
                  <c:if test="${not empty fieldErrors['email']}">
                    <span class="field-error"><c:out value="${fieldErrors['email']}"/></span>
                  </c:if>
                </div>

                <div class="form-group">
                  <label class="form-label" for="mobile">Mobile Number *</label>
                  <input id="mobile" name="mobile" type="tel"
                         class="form-control ${not empty fieldErrors['mobile'] ? 'is-invalid' : ''}"
                         value="<c:out value='${customer.mobile}'/>" required maxlength="25">
                  <c:if test="${not empty fieldErrors['mobile']}">
                    <span class="field-error"><c:out value="${fieldErrors['mobile']}"/></span>
                  </c:if>
                </div>

                <div class="form-group">
                  <label class="form-label" for="company">Company / Organization</label>
                  <input id="company" name="company" type="text"
                         class="form-control ${not empty fieldErrors['company'] ? 'is-invalid' : ''}"
                         value="<c:out value='${customer.company}'/>" maxlength="120">
                  <c:if test="${not empty fieldErrors['company']}">
                    <span class="field-error"><c:out value="${fieldErrors['company']}"/></span>
                  </c:if>
                </div>

                <div class="form-group full-span">
                  <label class="form-label" for="address">Complete Address *</label>
                  <textarea id="address" name="address" rows="3"
                            class="form-control ${not empty fieldErrors['address'] ? 'is-invalid' : ''}"
                            required maxlength="500"><c:out value="${customer.address}"/></textarea>
                  <c:if test="${not empty fieldErrors['address']}">
                    <span class="field-error"><c:out value="${fieldErrors['address']}"/></span>
                  </c:if>
                </div>
              </div>

              <div class="form-actions">
                <a href="${pageContext.request.contextPath}/customer/dashboard" class="btn btn-outline">Back to Overview</a>
                <button type="submit" class="btn btn-primary">Save Profile</button>
              </div>
            </form>
          </div>
        </section>

        <section id="security" class="card">
          <div class="card-header">
            <div>
              <h2 class="card-title">Security &amp; Password</h2>
              <p class="card-subtitle">Update your Customer Portal password</p>
            </div>
          </div>

          <div class="card-pad">
            <c:if test="${not empty passwordErrorMessage}">
              <div class="alert alert-danger" role="alert">
                <span><c:out value="${passwordErrorMessage}"/></span>
              </div>
            </c:if>

            <form action="${pageContext.request.contextPath}/customer/password" method="post" class="auth-form">
              <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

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
                         data-strength-target="custStrengthBar" data-strength-label="custStrengthLabel" required minlength="8">
                  <button type="button" class="password-toggle" data-toggle-password="newPassword" aria-label="Show password">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="16" height="16">
                      <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/>
                    </svg>
                  </button>
                </div>
                <div class="strength-meter">
                  <div class="strength-track"><div id="custStrengthBar" class="strength-bar"></div></div>
                  <span id="custStrengthLabel">Enter 8+ chars</span>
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

              <button type="submit" class="btn btn-primary" style="width: 100%;">Change Password</button>
            </form>

            <div class="field-hint" style="margin-top: 16px; padding: 12px; border-radius: var(--radius-sm); background: var(--bg-subtle);">
              <strong>Account Status Policy:</strong>
              Your status (<strong><c:out value="${customer.status}"/></strong>) is maintained by your administrator. If deactivated, portal access is automatically restricted.
            </div>
          </div>
        </section>
      </div>
    </div>

    <%@ include file="/WEB-INF/views/layout/footer.jspf" %>
  </main>
</div>
