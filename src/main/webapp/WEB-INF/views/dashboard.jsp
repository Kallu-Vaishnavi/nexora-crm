<%@ include file="/WEB-INF/views/layout/head.jspf" %>
<body>
<div class="portal-shell">
  <%@ include file="/WEB-INF/views/layout/sidebar.jspf" %>

  <main class="portal-main">
    <%@ include file="/WEB-INF/views/layout/topbar.jspf" %>

    <div class="portal-content">
      <%@ include file="/WEB-INF/views/layout/flash.jspf" %>

      <!-- Intelligent Welcome Hero & Date Range / Customization Bar -->
      <section class="hero-banner card">
        <div>
          <div class="hero-eyebrow">Operations Intelligence</div>
          <h2 class="hero-heading">Welcome back, <c:out value="${sessionScope.loggedInAdmin.fullName}"/></h2>
          <p class="hero-desc">
            <c:choose>
              <c:when test="${stats.totalCustomers == 0}">
                No customers yet. Add your first customer or import a CSV to activate live analytics.
              </c:when>
              <c:otherwise>
                Tracking <strong>${stats.totalCustomers}</strong> account(s) &middot;
                <strong>${stats.activePercentage}%</strong> active retention &middot;
                <strong>${stats.addedInSelectedRange}</strong> added in last ${growthRange} days.
              </c:otherwise>
            </c:choose>
          </p>
        </div>

        <div class="hero-actions">
          <div class="range-pills" role="group" aria-label="Growth Date Range">
            <a href="${pageContext.request.contextPath}/dashboard?range=7" class="range-pill ${growthRange == 7 ? 'active' : ''}">7D</a>
            <a href="${pageContext.request.contextPath}/dashboard?range=14" class="range-pill ${growthRange == 14 ? 'active' : ''}">14D</a>
            <a href="${pageContext.request.contextPath}/dashboard?range=30" class="range-pill ${growthRange == 30 ? 'active' : ''}">30D</a>
          </div>
          <a href="${pageContext.request.contextPath}/customers/import" class="btn btn-outline btn-sm">Import CSV</a>
          <a href="${pageContext.request.contextPath}/customers/export" class="btn btn-outline btn-sm">Export CSV</a>
          <a href="${pageContext.request.contextPath}/automations" class="btn btn-accent btn-sm">Automations</a>
        </div>
      </section>

      <!-- Widget Customization Bar (Persisted in MySQL app_settings) -->
      <details class="card toolbar-card" style="margin-bottom: 18px;">
        <summary style="cursor: pointer; font-weight: 600; font-size: 13px; color: var(--text-secondary);">
          Customize Dashboard Widgets
        </summary>
        <form action="${pageContext.request.contextPath}/dashboard/widgets" method="post" style="margin-top: 12px; display: flex; align-items: center; justify-content: space-between; gap: 14px; flex-wrap: wrap;">
          <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
          <div style="display: flex; gap: 14px; flex-wrap: wrap;">
            <label style="display: inline-flex; align-items: center; gap: 6px; font-size: 13px;">
              <input type="checkbox" name="widget" value="kpis" ${enabledWidgets.contains('kpis') ? 'checked' : ''}> KPI Summary
            </label>
            <label style="display: inline-flex; align-items: center; gap: 6px; font-size: 13px;">
              <input type="checkbox" name="widget" value="analytics" ${enabledWidgets.contains('analytics') ? 'checked' : ''}> Growth Chart
            </label>
            <label style="display: inline-flex; align-items: center; gap: 6px; font-size: 13px;">
              <input type="checkbox" name="widget" value="segments" ${enabledWidgets.contains('segments') ? 'checked' : ''}> Retention &amp; Segments
            </label>
            <label style="display: inline-flex; align-items: center; gap: 6px; font-size: 13px;">
              <input type="checkbox" name="widget" value="viewed" ${enabledWidgets.contains('viewed') ? 'checked' : ''}> Recently Viewed
            </label>
            <label style="display: inline-flex; align-items: center; gap: 6px; font-size: 13px;">
              <input type="checkbox" name="widget" value="recent" ${enabledWidgets.contains('recent') ? 'checked' : ''}> Recently Registered
            </label>
            <label style="display: inline-flex; align-items: center; gap: 6px; font-size: 13px;">
              <input type="checkbox" name="widget" value="activity" ${enabledWidgets.contains('activity') ? 'checked' : ''}> Activity Feed
            </label>
          </div>
          <button type="submit" class="btn btn-primary btn-sm">Save Layout</button>
        </form>
      </details>

      <!-- 1. KPI Strip -->
      <c:if test="${enabledWidgets.contains('kpis')}">
        <section class="kpi-grid" aria-label="Customer Metrics Overview">
          <article class="kpi-card card card-hover">
            <div class="kpi-head">
              <span class="kpi-label">Total Customers</span>
              <span class="kpi-icon" aria-hidden="true">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round">
                  <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/>
                </svg>
              </span>
            </div>
            <div class="kpi-value" data-count-target="${stats.totalCustomers}">${stats.totalCustomers}</div>
            <div class="kpi-foot">${stats.portalEnabledCustomers} with Customer Portal (${stats.portalPercentage}%)</div>
          </article>

          <article class="kpi-card card card-hover">
            <div class="kpi-head">
              <span class="kpi-label">Active Customers</span>
              <span class="kpi-icon" aria-hidden="true">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round">
                  <polyline points="20 6 9 17 4 12"/>
                </svg>
              </span>
            </div>
            <div class="kpi-value" data-count-target="${stats.activeCustomers}">${stats.activeCustomers}</div>
            <div class="kpi-foot">${stats.activePercentage}% active retention rate</div>
          </article>

          <article class="kpi-card card card-hover">
            <div class="kpi-head">
              <span class="kpi-label">Inactive Customers</span>
              <span class="kpi-icon" aria-hidden="true">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round">
                  <circle cx="12" cy="12" r="9"/><line x1="9" y1="12" x2="15" y2="12"/>
                </svg>
              </span>
            </div>
            <div class="kpi-value" data-count-target="${stats.inactiveCustomers}">${stats.inactiveCustomers}</div>
            <div class="kpi-foot">${stats.inactivePercentage}% paused or restricted</div>
          </article>

          <article class="kpi-card card card-hover">
            <div class="kpi-head">
              <span class="kpi-label">Acquisition (${growthRange}d)</span>
              <span class="kpi-icon" aria-hidden="true">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round">
                  <polyline points="23 6 13.5 15.5 8.5 10.5 1 18"/><polyline points="17 6 23 6 23 12"/>
                </svg>
              </span>
            </div>
            <div class="kpi-value" data-count-target="${stats.addedInSelectedRange}">${stats.addedInSelectedRange}</div>
            <div class="kpi-foot">
              ${stats.growthDeltaPercent >= 0 ? '+' : ''}${stats.growthDeltaPercent}% vs prior ${growthRange}d window
            </div>
          </article>
        </section>
      </c:if>

      <!-- 2. Growth Visualization & Segment Distribution -->
      <c:if test="${enabledWidgets.contains('analytics') or enabledWidgets.contains('segments')}">
        <section class="dashboard-bento">
          <c:if test="${enabledWidgets.contains('analytics')}">
            <article class="card">
              <div class="card-header">
                <div>
                  <h2 class="card-title">Customer Registration Growth</h2>
                  <p class="card-subtitle">Daily registrations queried directly from MySQL (last ${growthRange} days)</p>
                </div>
                <span class="badge badge-accent">${stats.addedInSelectedRange} New</span>
              </div>
              <div class="card-pad">
                <c:choose>
                  <c:when test="${stats.totalCustomers == 0}">
                    <div class="empty-state"><strong>No Registration Data Yet</strong><br>No customers yet. Add your first customer to get started.</div>
                  </c:when>
                  <c:otherwise>
                    <div class="growth-chart" role="img" aria-label="Customer daily registration chart">
                      <c:forEach var="pt" items="${stats.growthPoints}">
                        <div class="growth-bar-col" tabindex="0" title="${pt.label}: ${pt.count} customer(s)">
                          <span class="growth-tooltip">${pt.label} &middot; ${pt.count}</span>
                          <span class="growth-bar-count">${pt.count}</span>
                          <div class="growth-bar-track">
                            <div class="growth-bar-fill" style="height: ${pt.percentHeight}%;"></div>
                          </div>
                          <span class="growth-bar-label"><c:out value="${pt.label}"/></span>
                        </div>
                      </c:forEach>
                    </div>
                  </c:otherwise>
                </c:choose>
              </div>
            </article>
          </c:if>

          <c:if test="${enabledWidgets.contains('segments')}">
            <article class="card">
              <div class="card-header">
                <div>
                  <h2 class="card-title">Segmentation &amp; Portfolio Health</h2>
                  <p class="card-subtitle">Real-time status split &amp; automated customer tiers</p>
                </div>
                <a href="${pageContext.request.contextPath}/customers" class="btn btn-outline btn-sm">Explore</a>
              </div>
              <div class="card-pad">
                <div class="progress-row">
                  <div class="progress-meta">
                    <span>Active vs Inactive</span>
                    <span>${stats.activeCustomers} / ${stats.totalCustomers} (${stats.activePercentage}%)</span>
                  </div>
                  <div class="progress-track">
                    <div class="progress-fill" style="width: ${stats.activePercentage}%;"></div>
                  </div>
                </div>

                <div class="progress-row">
                  <div class="progress-meta">
                    <span>Portal Adoption</span>
                    <span>${stats.portalEnabledCustomers} enabled (${stats.portalPercentage}%)</span>
                  </div>
                  <div class="progress-track">
                    <div class="progress-fill info" style="width: ${stats.portalPercentage}%;"></div>
                  </div>
                </div>

                <div style="margin-top: 16px; padding-top: 14px; border-top: 1px solid var(--border); display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 10px;">
                  <div style="padding: 10px 12px; border-radius: var(--radius-sm); background: var(--bg-subtle);">
                    <div class="kpi-label">Enterprise</div>
                    <strong style="font-size: 18px;">${stats.segmentCounts['ENTERPRISE']}</strong>
                  </div>
                  <div style="padding: 10px 12px; border-radius: var(--radius-sm); background: var(--bg-subtle);">
                    <div class="kpi-label">VIP Accounts</div>
                    <strong style="font-size: 18px;">${stats.segmentCounts['VIP']}</strong>
                  </div>
                  <div style="padding: 10px 12px; border-radius: var(--radius-sm); background: var(--bg-subtle);">
                    <div class="kpi-label">SMB</div>
                    <strong style="font-size: 18px;">${stats.segmentCounts['SMB']}</strong>
                  </div>
                  <div style="padding: 10px 12px; border-radius: var(--radius-sm); background: var(--bg-subtle);">
                    <div class="kpi-label">Standard</div>
                    <strong style="font-size: 18px;">${stats.segmentCounts['STANDARD']}</strong>
                  </div>
                </div>
              </div>
            </article>
          </c:if>
        </section>
      </c:if>

      <!-- Recently Viewed Customers Strip -->
      <c:if test="${enabledWidgets.contains('viewed') and not empty recentlyViewed}">
        <section class="card" style="margin-bottom: 20px;">
          <div class="card-header">
            <div>
              <h2 class="card-title">Recently Viewed Profiles</h2>
              <p class="card-subtitle">Quick resume from your current session</p>
            </div>
          </div>
          <div class="card-pad" style="display: flex; flex-wrap: wrap; gap: 10px;">
            <c:forEach var="rv" items="${recentlyViewed}">
              <a href="${pageContext.request.contextPath}/customers/view?id=${rv.id}"
                 class="btn btn-outline btn-sm" style="gap: 8px;">
                <span class="code-pill">${rv.customerCode}</span>
                <span><c:out value="${rv.fullName}"/></span>
              </a>
            </c:forEach>
          </div>
        </section>
      </c:if>

      <!-- 3. Recent Customers + Recent Activity & Automation Feed -->
      <c:if test="${enabledWidgets.contains('recent') or enabledWidgets.contains('activity')}">
        <section class="dashboard-lower">
          <c:if test="${enabledWidgets.contains('recent')}">
            <article class="card">
              <div class="card-header">
                <div>
                  <h2 class="card-title">Recently Added Customers</h2>
                  <p class="card-subtitle">Latest accounts registered in NEXORA CRM</p>
                </div>
                <a href="${pageContext.request.contextPath}/customers" class="btn btn-outline btn-sm">View All</a>
              </div>
              <c:choose>
                <c:when test="${empty stats.recentCustomers}">
                  <div class="empty-state">No customers yet. Add your first customer to get started.</div>
                </c:when>
                <c:otherwise>
                  <div class="table-wrap">
                    <table class="data-table">
                      <thead>
                        <tr>
                          <th>Customer</th>
                          <th>Segment</th>
                          <th>Status</th>
                          <th style="text-align: right;">Action</th>
                        </tr>
                      </thead>
                      <tbody>
                        <c:forEach var="c" items="${stats.recentCustomers}">
                          <tr>
                            <td>
                              <div class="customer-cell">
                                <div class="avatar-circle"><c:out value="${c.initials}"/></div>
                                <div>
                                  <div class="customer-name"><c:out value="${c.fullName}"/></div>
                                  <div class="customer-sub"><c:out value="${c.email}"/></div>
                                </div>
                              </div>
                            </td>
                            <td><span class="badge badge-neutral"><c:out value="${c.segment}"/></span></td>
                            <td>
                              <span class="badge ${c.activeStatus ? 'badge-active' : 'badge-inactive'}">
                                <span class="badge-dot"></span><c:out value="${c.status}"/>
                              </span>
                            </td>
                            <td style="text-align: right;">
                              <a href="${pageContext.request.contextPath}/customers/view?id=${c.id}" class="btn btn-outline btn-sm">Open</a>
                            </td>
                          </tr>
                        </c:forEach>
                      </tbody>
                    </table>
                  </div>
                  <div class="mobile-cards">
                    <c:forEach var="c" items="${stats.recentCustomers}">
                      <div class="mobile-customer-card">
                        <div class="mobile-card-top">
                          <div class="customer-cell">
                            <div class="avatar-circle"><c:out value="${c.initials}"/></div>
                            <div>
                              <div class="customer-name"><c:out value="${c.fullName}"/></div>
                              <div class="customer-sub"><c:out value="${c.email}"/></div>
                            </div>
                          </div>
                          <span class="badge ${c.activeStatus ? 'badge-active' : 'badge-inactive'}"><c:out value="${c.status}"/></span>
                        </div>
                        <div class="mobile-card-actions">
                          <span class="badge badge-neutral"><c:out value="${c.segment}"/></span>
                          <a href="${pageContext.request.contextPath}/customers/view?id=${c.id}" class="btn btn-outline btn-sm">Open Profile</a>
                        </div>
                      </div>
                    </c:forEach>
                  </div>
                </c:otherwise>
              </c:choose>
            </article>
          </c:if>

          <c:if test="${enabledWidgets.contains('activity')}">
            <article class="card">
              <div class="card-header">
                <div>
                  <h2 class="card-title">Recent Activity</h2>
                  <p class="card-subtitle">Live audit stream &amp; automated rule triggers</p>
                </div>
                <a href="${pageContext.request.contextPath}/automations" class="btn btn-outline btn-sm">Rule Runs</a>
              </div>
              <c:choose>
                <c:when test="${empty stats.recentActivities}">
                  <div class="empty-state">No activity events recorded yet.</div>
                </c:when>
                <c:otherwise>
                  <ul class="activity-list">
                    <c:forEach var="act" items="${stats.recentActivities}">
                      <li class="activity-item">
                        <span class="activity-dot" aria-hidden="true"></span>
                        <div style="min-width: 0; flex: 1;">
                          <div class="activity-desc"><c:out value="${act.description}"/></div>
                          <div class="activity-meta">
                            <c:out value="${act.actorName}"/> &middot; <c:out value="${act.formattedCreatedAt}"/>
                          </div>
                        </div>
                      </li>
                    </c:forEach>
                  </ul>
                </c:otherwise>
              </c:choose>
            </article>
          </c:if>
        </section>
      </c:if>
    </div>

    <%@ include file="/WEB-INF/views/layout/footer.jspf" %>
  </main>
</div>
