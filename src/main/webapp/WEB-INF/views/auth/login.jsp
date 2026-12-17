<%@ include file="/WEB-INF/views/layout/head.jspf" %>
<body class="auth-page">
<%@ include file="/WEB-INF/views/layout/auth_topbar.jspf" %>

<main class="auth-main">
  <div class="auth-container">
    <section class="auth-intro">
      <span class="auth-eyebrow">Enterprise Liquid Glass CRM</span>
      <h1 class="auth-headline">Unified customer intelligence, built for precision.</h1>
      <p class="auth-lead">
        Manage customer accounts, segment portfolios, automate onboarding workflows, and track live retention analytics from one cohesive workspace.
      </p>
      <ul class="auth-features">
        <li>
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <polyline points="20 6 9 17 4 12"/>
          </svg>
          <span>Real-time MySQL 8 analytics, bulk segmentation &amp; validated CSV import</span>
        </li>
        <li>
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <polygon points="13 2 3 14 12 14 11 22 21 10 12 10 13 2"/>
          </svg>
          <span>Rule-based automation triggers with full audit &amp; execution history</span>
        </li>
        <li>
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <rect x="3" y="11" width="18" height="11" rx="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/>
          </svg>
          <span>PBKDF2-SHA256 credential hashing, CSRF tokens &amp; portal isolation</span>
        </li>
      </ul>
    </section>

    <section class="auth-card" aria-label="Administrator Sign In">
      <h2 class="auth-card-title">Admin Sign In</h2>
      <p class="auth-card-subtitle">Access the NEXORA CRM administrator workspace.</p>

      <c:if test="${not empty applicationScope.nexoraDbInitError}">
        <div class="alert alert-danger" role="alert">
          <span><c:out value="${applicationScope.nexoraDbInitError}"/></span>
        </div>
      </c:if>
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

      <form action="${pageContext.request.contextPath}/login" method="post" autocomplete="on" class="auth-form">
        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

        <div class="form-group">
          <label class="form-label" for="username">Administrator Username</label>
          <input id="username" name="username" type="text" class="form-control"
                 placeholder="Enter admin username"
                 value="<c:out value='${username}'/>" required autofocus>
        </div>

        <div class="form-group">
          <label class="form-label" for="password">Password</label>
          <div class="input-wrap">
            <input id="password" name="password" type="password" class="form-control"
                   placeholder="Enter password" required>
            <button type="button" class="password-toggle" data-toggle-password="password" aria-label="Show password">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="16" height="16">
                <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/>
              </svg>
            </button>
          </div>
        </div>

        <button type="submit" class="btn btn-primary" style="width: 100%;">Sign In to Admin Console</button>
      </form>

      <div class="auth-switch">
        <span>Customer Portal:</span>
        <div>
          <a href="${pageContext.request.contextPath}/customer/login">Customer Sign In</a>
          <c:if test="${allowRegistration ne false}">
            &nbsp;&middot;&nbsp;<a href="${pageContext.request.contextPath}/register">Create Account</a>
          </c:if>
        </div>
      </div>
    </section>
  </div>
</main>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
