<%@ include file="/WEB-INF/views/layout/head.jspf" %>
<body class="error-shell">
<%@ include file="/WEB-INF/views/layout/auth_topbar.jspf" %>

<main class="error-main">
  <section class="error-card card">
    <div class="error-code">500</div>
    <h1 class="auth-card-title">Unexpected Application Error</h1>
    <p class="auth-card-subtitle" style="margin-bottom: 22px;">
      NEXORA CRM encountered an internal error while processing your request. Verify MySQL connectivity in Settings if the problem persists.
    </p>
    <div style="display: flex; justify-content: center; gap: 10px; flex-wrap: wrap;">
      <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-primary">Return to Dashboard</a>
      <a href="${pageContext.request.contextPath}/login" class="btn btn-outline">Sign In</a>
    </div>
  </section>
</main>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
