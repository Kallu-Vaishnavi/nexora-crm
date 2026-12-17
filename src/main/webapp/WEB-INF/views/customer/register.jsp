<%@ include file="/WEB-INF/views/layout/head.jspf" %>
<body class="auth-page">
<%@ include file="/WEB-INF/views/layout/auth_topbar.jspf" %>

<main class="auth-main">
  <div class="auth-container auth-wide">
    <section class="auth-intro">
      <span class="auth-eyebrow">Self-Service Onboarding</span>
      <h1 class="auth-headline">Create your NEXORA customer workspace.</h1>
      <p class="auth-lead">
        Register your account with instant duplicate verification, automated business segmentation, and a dedicated self-service dashboard.
      </p>
      <ul class="auth-features">
        <li>
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <polyline points="20 6 9 17 4 12"/>
          </svg>
          <span>Automatic unique NEXORA customer code generation</span>
        </li>
        <li>
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <polygon points="13 2 3 14 12 14 11 22 21 10 12 10 13 2"/>
          </svg>
          <span>Instant profile access and onboarding activity audit</span>
        </li>
      </ul>
    </section>

    <section class="auth-card" aria-label="Create Customer Account">
      <h2 class="auth-card-title">Create Customer Account</h2>
      <p class="auth-card-subtitle">Complete your profile details below to get started.</p>

      <c:if test="${not empty errorMessage}">
        <div class="alert alert-danger" role="alert">
          <span><c:out value="${errorMessage}"/></span>
        </div>
      </c:if>

      <c:choose>
        <c:when test="${allowRegistration eq false}">
          <div class="alert alert-danger">
            <span>Self-service customer registration is currently disabled by your administrator.</span>
          </div>
          <a href="${pageContext.request.contextPath}/customer/login" class="btn btn-outline" style="width: 100%;">Return to Customer Sign In</a>
        </c:when>
        <c:otherwise>
          <form action="${pageContext.request.contextPath}/register" method="post" novalidate>
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

            <div class="form-grid">
              <div class="form-group">
                <label class="form-label" for="fullName">Full Name *</label>
                <input id="fullName" name="fullName" type="text"
                       class="form-control ${not empty fieldErrors['fullName'] ? 'is-invalid' : ''}"
                       placeholder="Full name"
                       value="<c:out value='${formCustomer.fullName}'/>" required maxlength="120">
                <c:if test="${not empty fieldErrors['fullName']}">
                  <span class="field-error"><c:out value="${fieldErrors['fullName']}"/></span>
                </c:if>
              </div>

              <div class="form-group">
                <label class="form-label" for="email">Email Address *</label>
                <input id="email" name="email" type="email"
                       class="form-control ${not empty fieldErrors['email'] ? 'is-invalid' : ''}"
                       placeholder="Enter your email address"
                       value="<c:out value='${formCustomer.email}'/>" required maxlength="150">
                <c:if test="${not empty fieldErrors['email']}">
                  <span class="field-error"><c:out value="${fieldErrors['email']}"/></span>
                </c:if>
              </div>

              <div class="form-group">
                <label class="form-label" for="mobile">Mobile Number *</label>
                <input id="mobile" name="mobile" type="tel"
                       class="form-control ${not empty fieldErrors['mobile'] ? 'is-invalid' : ''}"
                       placeholder="+91 98000 00000"
                       value="<c:out value='${formCustomer.mobile}'/>" required maxlength="25">
                <c:if test="${not empty fieldErrors['mobile']}">
                  <span class="field-error"><c:out value="${fieldErrors['mobile']}"/></span>
                </c:if>
              </div>

              <div class="form-group">
                <label class="form-label" for="company">Company</label>
                <input id="company" name="company" type="text"
                       class="form-control ${not empty fieldErrors['company'] ? 'is-invalid' : ''}"
                       placeholder="Optional organization"
                       value="<c:out value='${formCustomer.company}'/>" maxlength="120">
                <c:if test="${not empty fieldErrors['company']}">
                  <span class="field-error"><c:out value="${fieldErrors['company']}"/></span>
                </c:if>
              </div>

              <div class="form-group full-span">
                <label class="form-label" for="address">Complete Address *</label>
                <textarea id="address" name="address" rows="2"
                          class="form-control ${not empty fieldErrors['address'] ? 'is-invalid' : ''}"
                          placeholder="Street, city, state, postal code"
                          required maxlength="500"><c:out value="${formCustomer.address}"/></textarea>
                <c:if test="${not empty fieldErrors['address']}">
                  <span class="field-error"><c:out value="${fieldErrors['address']}"/></span>
                </c:if>
              </div>

              <div class="form-group">
                <label class="form-label" for="password">Password (min 8) *</label>
                <div class="input-wrap">
                  <input id="password" name="password" type="password"
                         class="form-control ${not empty fieldErrors['password'] ? 'is-invalid' : ''}"
                         data-strength-target="regStrengthBar"
                         data-strength-label="regStrengthLabel"
                         required minlength="8">
                  <button type="button" class="password-toggle" data-toggle-password="password" aria-label="Show password">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="16" height="16">
                      <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/>
                    </svg>
                  </button>
                </div>
                <div class="strength-meter">
                  <div class="strength-track"><div id="regStrengthBar" class="strength-bar"></div></div>
                  <span id="regStrengthLabel">Enter 8+ chars</span>
                </div>
                <c:if test="${not empty fieldErrors['password']}">
                  <span class="field-error"><c:out value="${fieldErrors['password']}"/></span>
                </c:if>
              </div>

              <div class="form-group">
                <label class="form-label" for="confirmPassword">Confirm Password *</label>
                <div class="input-wrap">
                  <input id="confirmPassword" name="confirmPassword" type="password"
                         class="form-control ${not empty fieldErrors['confirmPassword'] ? 'is-invalid' : ''}"
                         required minlength="8">
                  <button type="button" class="password-toggle" data-toggle-password="confirmPassword" aria-label="Show password">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="16" height="16">
                      <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/>
                    </svg>
                  </button>
                </div>
                <c:if test="${not empty fieldErrors['confirmPassword']}">
                  <span class="field-error"><c:out value="${fieldErrors['confirmPassword']}"/></span>
                </c:if>
              </div>
            </div>

            <button type="submit" class="btn btn-primary" style="width: 100%; margin-top: 16px;">Create Account</button>
          </form>
        </c:otherwise>
      </c:choose>

      <div class="auth-switch">
        <span>Already registered? <a href="${pageContext.request.contextPath}/customer/login">Customer Sign In</a></span>
        <a href="${pageContext.request.contextPath}/login">Admin Sign In</a>
      </div>
    </section>
  </div>
</main>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
