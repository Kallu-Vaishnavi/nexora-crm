<%@ include file="/WEB-INF/views/layout/head.jspf" %>
<body>
<div class="portal-shell">
  <%@ include file="/WEB-INF/views/layout/customer_sidebar.jspf" %>

  <main class="portal-main">
    <%@ include file="/WEB-INF/views/layout/customer_topbar.jspf" %>

    <div class="portal-content">
      <%@ include file="/WEB-INF/views/layout/flash.jspf" %>

      <section class="hero-banner card">
        <div>
          <div class="hero-eyebrow">Customer Self-Service</div>
          <h2 class="hero-heading">Welcome, <c:out value="${customer.fullName}"/></h2>
          <p class="hero-desc">
            Customer Code <span class="code-pill"><c:out value="${customer.customerCode}"/></span>
            &middot; Tier: <span class="badge badge-neutral"><c:out value="${customer.segment}"/></span>
            &middot; Status: <strong><c:out value="${customer.status}"/></strong>
          </p>
        </div>
        <div class="hero-actions">
          <a href="${pageContext.request.contextPath}/customer/profile#security" class="btn btn-outline btn-sm">Password &amp; Security</a>
          <a href="${pageContext.request.contextPath}/customer/profile" class="btn btn-primary btn-sm">Edit Profile</a>
        </div>
      </section>

      <section class="kpi-grid" aria-label="Account Overview Metrics">
        <article class="kpi-card card card-hover">
          <div class="kpi-head">
            <span class="kpi-label">Account Status</span>
            <span class="badge ${customer.activeStatus ? 'badge-active' : 'badge-inactive'}">Live</span>
          </div>
          <div class="kpi-value" style="font-size: 24px;"><c:out value="${customer.status}"/></div>
          <div class="kpi-foot">Maintained by workspace administrator</div>
        </article>

        <article class="kpi-card card card-hover">
          <div class="kpi-head">
            <span class="kpi-label">Customer ID</span>
          </div>
          <div class="kpi-value" style="font-size: 24px;"><c:out value="${customer.customerCode}"/></div>
          <div class="kpi-foot"><c:out value="${empty customer.company ? 'Individual Account' : customer.company}"/></div>
        </article>

        <article class="kpi-card card card-hover">
          <div class="kpi-head">
            <span class="kpi-label">Registered Date</span>
          </div>
          <div class="kpi-value" style="font-size: 22px;"><c:out value="${customer.formattedCreatedDate}"/></div>
          <div class="kpi-foot">Segment: <c:out value="${customer.segment}"/></div>
        </article>

        <article class="kpi-card card card-hover">
          <div class="kpi-head">
            <span class="kpi-label">Last Updated</span>
          </div>
          <div class="kpi-value" style="font-size: 16px; line-height: 1.35;"><c:out value="${customer.formattedUpdatedAt}"/></div>
          <div class="kpi-foot">Last login: <c:out value="${customer.formattedLastLogin}"/></div>
        </article>
      </section>

      <section class="dashboard-bento">
        <article class="card">
          <div class="card-header">
            <div>
              <h2 class="card-title">Personal Profile Summary</h2>
              <p class="card-subtitle">Your personal NEXORA CRM contact &amp; account information</p>
            </div>
            <a href="${pageContext.request.contextPath}/customer/profile" class="btn btn-primary btn-sm">Edit Profile</a>
          </div>
          <div class="card-pad">
            <div class="detail-grid">
              <div>
                <div class="detail-item-label">Full Name</div>
                <div class="detail-item-value"><c:out value="${customer.fullName}"/></div>
              </div>
              <div>
                <div class="detail-item-label">Email Address</div>
                <div class="detail-item-value"><c:out value="${customer.email}"/></div>
              </div>
              <div>
                <div class="detail-item-label">Mobile Number</div>
                <div class="detail-item-value"><c:out value="${customer.mobile}"/></div>
              </div>
              <div>
                <div class="detail-item-label">Company</div>
                <div class="detail-item-value"><c:out value="${empty customer.company ? 'Not specified' : customer.company}"/></div>
              </div>
              <div style="grid-column: 1 / -1;">
                <div class="detail-item-label">Registered Address</div>
                <div class="detail-item-value"><c:out value="${customer.address}"/></div>
              </div>
            </div>
            <div style="margin-top: 18px; padding-top: 14px; border-top: 1px solid var(--border); display: flex; justify-content: space-between; align-items: center; gap: 10px; flex-wrap: wrap;">
              <span class="field-hint">
                Need account assistance? Contact <a href="mailto:<c:out value='${supportEmail}'/>"><c:out value="${supportEmail}"/></a>
              </span>
              <a href="${pageContext.request.contextPath}/customer/profile#security" class="btn btn-outline btn-sm">Change Password</a>
            </div>
          </div>
        </article>

        <article class="card">
          <div class="card-header">
            <div>
              <h2 class="card-title">Account Activity</h2>
              <p class="card-subtitle">Recent security &amp; profile actions</p>
            </div>
          </div>
          <c:choose>
            <c:when test="${empty activities}">
              <div class="empty-state">No recent activity entries yet.</div>
            </c:when>
            <c:otherwise>
              <ul class="activity-list">
                <c:forEach var="act" items="${activities}">
                  <li class="activity-item">
                    <span class="activity-dot" aria-hidden="true"></span>
                    <div style="min-width: 0; flex: 1;">
                      <div class="activity-desc"><c:out value="${act.description}"/></div>
                      <div class="activity-meta"><c:out value="${act.formattedCreatedAt}"/></div>
                    </div>
                  </li>
                </c:forEach>
              </ul>
            </c:otherwise>
          </c:choose>
        </article>
      </section>
    </div>

    <%@ include file="/WEB-INF/views/layout/footer.jspf" %>
  </main>
</div>
