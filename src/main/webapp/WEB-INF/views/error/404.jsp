<%@ include file="/WEB-INF/views/layout/head.jspf" %>
<body class="error-shell">
<%@ include file="/WEB-INF/views/layout/auth_topbar.jspf" %>

<main class="error-main">
  <section class="error-card card">
    <div class="error-code">404</div>
    <h1 class="auth-card-title">Page Not Found</h1>
    <p class="auth-card-subtitle" style="margin-bottom: 22px;">
      The NEXORA CRM route you requested does not exist or has moved.
    </p>
    <div style="display: flex; justify-content: center; gap: 10px; flex-wrap: wrap;">
      <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-primary">Go to Dashboard</a>
      <a href="${pageContext.request.contextPath}/customer/dashboard" class="btn btn-outline">Customer Portal</a>
    </div>
  </section>
</main>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
