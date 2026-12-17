<%@ include file="/WEB-INF/views/layout/head.jspf" %>
<body class="auth-page">
<%@ include file="/WEB-INF/views/layout/auth_topbar.jspf" %>

<main class="auth-main">
  <div class="auth-container">
    <section class="auth-intro">
      <span class="auth-eyebrow">Customer Self-Service Portal</span>
      <h1 class="auth-headline">Your account profile &amp; workspace access.</h1>
      <p class="auth-lead">
        Review your active account status, keep your contact details current, inspect recent account activity, and manage security credentials anytime.
      </p>
      <ul class="auth-features">
        <li>
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/>
          </svg>
          <span>Direct profile management &amp; real-time status verification</span>
        </li>
        <li>
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <rect x="3" y="11" width="18" height="11" rx="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/>
          </svg>
          <span>Role-isolated portal security with instant password updates</span>
        </li>
      </ul>
    </section>

    <section class="auth-card" aria-label="Customer Sign In">
      <h2 class="auth-card-title">Customer Sign In</h2>
      <p class="auth-card-subtitle">Access your personal NEXORA CRM portal account.</p>

      <c:if test="${not empty errorMessage}">
        <div class="alert alert-danger" role="alert">
          <span><c:out value="${errorMessage}"/></span>
        </div>
      </c:if>
      <c:if test="${not empty infoMessage}">
        <div class="alert alert-success" data-auto-dismiss="true" role="status">
          <span><c:out value="${infoMessage}"/></span>
          <button type="button" class="alert-close" aria-label="Dismiss">&times;</button>
        </div>
      </c:if>

      <form action="${pageContext.request.contextPath}/customer/login" method="post" autocomplete="on" class="auth-form">
        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

        <div class="form-group">
          <label class="form-label" for="email">Email Address</label>
          <input id="email" name="email" type="email" class="form-control"
                 placeholder="Enter your email address"
                 value="<c:out value='${email}'/>" required autofocus>
        </div>

        <div class="form-group">
          <label class="form-label" for="password">Password</label>
          <div class="input-wrap">
            <input id="password" name="password" type="password" class="form-control"
                   placeholder="Enter your password" required>
            <button type="button" class="password-toggle" data-toggle-password="password" aria-label="Show password">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="16" height="16">
                <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/>
              </svg>
            </button>
          </div>
        </div>

        <button type="submit" class="btn btn-primary" style="width: 100%;">Sign In to Customer Portal</button>
      </form>

      <div class="auth-switch">
        <c:if test="${allowRegistration ne false}">
          <span>New user? <a href="${pageContext.request.contextPath}/register">Create Account</a></span>
        </c:if>
        <a href="${pageContext.request.contextPath}/login">Admin Sign In</a>
      </div>
    </section>
  </div>
</main>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
