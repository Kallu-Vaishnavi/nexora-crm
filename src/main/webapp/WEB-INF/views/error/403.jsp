<%@ include file="/WEB-INF/views/layout/head.jspf" %>
<body class="error-shell">
<%@ include file="/WEB-INF/views/layout/auth_topbar.jspf" %>

<main class="error-main">
  <section class="error-card card">
    <div class="error-code">403</div>
    <h1 class="auth-card-title">Access Restricted</h1>
    <p class="auth-card-subtitle" style="margin-bottom: 22px;">
      You do not have permission to view this page or your security session has expired.
    </p>
    <div style="display: flex; justify-content: center; gap: 10px; flex-wrap: wrap;">
      <a href="${pageContext.request.contextPath}/login" class="btn btn-primary">Admin Sign In</a>
      <a href="${pageContext.request.contextPath}/customer/login" class="btn btn-outline">Customer Portal</a>
    </div>
  </section>
</main>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
