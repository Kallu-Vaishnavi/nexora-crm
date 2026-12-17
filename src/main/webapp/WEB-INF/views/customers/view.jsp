<%@ include file="/WEB-INF/views/layout/head.jspf" %>
<body>
<div class="portal-shell">
  <%@ include file="/WEB-INF/views/layout/sidebar.jspf" %>

  <main class="portal-main">
    <%@ include file="/WEB-INF/views/layout/topbar.jspf" %>

    <div class="portal-content" style="max-width: 1080px;">
      <%@ include file="/WEB-INF/views/layout/flash.jspf" %>

      <section class="hero-banner card">
        <div class="customer-cell" style="gap: 16px;">
          <div class="avatar-circle" style="width: 52px; height: 52px; font-size: 18px;">
            <c:out value="${customer.initials}"/>
          </div>
          <div>
            <div style="display: flex; align-items: center; gap: 8px; flex-wrap: wrap;">
              <h2 class="hero-heading"><c:out value="${customer.fullName}"/></h2>
              <span class="code-pill"><c:out value="${customer.customerCode}"/></span>
              <span class="badge badge-neutral"><c:out value="${customer.segment}"/></span>
              <span class="badge ${customer.activeStatus ? 'badge-active' : 'badge-inactive'}">
                <span class="badge-dot"></span><c:out value="${customer.status}"/>
              </span>
            </div>
            <p class="hero-desc">
              <c:out value="${customer.email}"/> &middot;
              <c:choose>
                <c:when test="${customer.portalEnabled}">Portal Access Enabled</c:when>
                <c:otherwise>Portal Access Not Configured</c:otherwise>
              </c:choose>
            </p>
          </div>
        </div>

        <div class="hero-actions">
          <a href="${pageContext.request.contextPath}/customers" class="btn btn-outline btn-sm">Back to Directory</a>
          <a href="${pageContext.request.contextPath}/customers/edit?id=${customer.id}" class="btn btn-primary btn-sm">Edit Customer</a>
          <form action="${pageContext.request.contextPath}/customers/status" method="post" style="display:inline;">
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
            <input type="hidden" name="id" value="${customer.id}">
            <input type="hidden" name="status" value="${customer.activeStatus ? 'INACTIVE' : 'ACTIVE'}">
            <input type="hidden" name="returnTo" value="/customers/view?id=${customer.id}">
            <button type="submit" class="btn btn-outline btn-sm">${customer.activeStatus ? 'Deactivate' : 'Activate'}</button>
          </form>
          <form action="${pageContext.request.contextPath}/customers/delete" method="post" style="display:inline;"
                data-confirm-title="Delete Customer"
                data-confirm-message="Permanently delete ${customer.fullName} (${customer.customerCode})?"
                data-confirm-label="Delete">
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
            <input type="hidden" name="id" value="${customer.id}">
            <button type="submit" class="btn btn-danger btn-sm">Delete</button>
          </form>
        </div>
      </section>

      <div class="dashboard-bento">
        <article class="card">
          <div class="card-header">
            <div>
              <h3 class="card-title">Customer Profile Details</h3>
              <p class="card-subtitle">Complete contact, segmentation, and registration record</p>
            </div>
          </div>
          <div class="card-pad">
            <div class="detail-grid">
              <div>
                <div class="detail-item-label">Full Name</div>
                <div class="detail-item-value"><c:out value="${customer.fullName}"/></div>
              </div>
              <div>
                <div class="detail-item-label">Customer ID</div>
                <div class="detail-item-value" style="display: flex; align-items: center; gap: 8px; flex-wrap: wrap;">
                  <span class="code-pill"><c:out value="${customer.customerCode}"/></span>
                  <button type="button" class="btn btn-ghost btn-sm" style="height: 26px; padding: 0 8px;" data-copy-text="<c:out value='${customer.customerCode}'/>">Copy</button>
                </div>
              </div>
              <div>
                <div class="detail-item-label">Email Address</div>
                <div class="detail-item-value" style="display: flex; align-items: center; gap: 8px; flex-wrap: wrap;">
                  <span><c:out value="${customer.email}"/></span>
                  <button type="button" class="btn btn-ghost btn-sm" style="height: 26px; padding: 0 8px;" data-copy-text="<c:out value='${customer.email}'/>">Copy</button>
                </div>
              </div>
              <div>
                <div class="detail-item-label">Mobile Number</div>
                <div class="detail-item-value"><c:out value="${customer.mobile}"/></div>
              </div>
              <div>
                <div class="detail-item-label">Company</div>
                <div class="detail-item-value"><c:out value="${empty customer.company ? 'Not specified' : customer.company}"/></div>
              </div>
              <div>
                <div class="detail-item-label">Segment</div>
                <div class="detail-item-value"><span class="badge badge-neutral"><c:out value="${customer.segment}"/></span></div>
              </div>
              <div>
                <div class="detail-item-label">Registered On</div>
                <div class="detail-item-value"><c:out value="${customer.formattedCreatedAt}"/></div>
              </div>
              <div>
                <div class="detail-item-label">Last Portal Sign-In</div>
                <div class="detail-item-value"><c:out value="${customer.formattedLastLogin}"/></div>
              </div>
              <div style="grid-column: 1 / -1;">
                <div class="detail-item-label">Complete Address</div>
                <div class="detail-item-value"><c:out value="${customer.address}"/></div>
              </div>
              <div style="grid-column: 1 / -1;">
                <div class="detail-item-label">Notes</div>
                <div class="detail-item-value"><c:out value="${empty customer.notes ? 'No internal notes recorded.' : customer.notes}"/></div>
              </div>
            </div>
          </div>
        </article>

        <article class="card">
          <div class="card-header">
            <div>
              <h3 class="card-title">Customer Activity History</h3>
              <p class="card-subtitle">Profile changes, portal logins &amp; status events</p>
            </div>
          </div>
          <c:choose>
            <c:when test="${empty customerActivities}">
              <div class="empty-state">No activity recorded for this account yet.</div>
            </c:when>
            <c:otherwise>
              <ul class="activity-list">
                <c:forEach var="act" items="${customerActivities}">
                  <li class="activity-item">
                    <span class="activity-dot" aria-hidden="true"></span>
                    <div>
                      <div class="activity-desc"><c:out value="${act.description}"/></div>
                      <div class="activity-meta"><c:out value="${act.actorName}"/> &middot; <c:out value="${act.formattedCreatedAt}"/></div>
                    </div>
                  </li>
                </c:forEach>
              </ul>
            </c:otherwise>
          </c:choose>
        </article>
      </div>
    </div>

    <%@ include file="/WEB-INF/views/layout/footer.jspf" %>
  </main>
</div>
