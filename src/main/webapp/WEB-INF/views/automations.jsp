<%@ include file="/WEB-INF/views/layout/head.jspf" %>
<body>
<div class="portal-shell">
  <%@ include file="/WEB-INF/views/layout/sidebar.jspf" %>

  <main class="portal-main">
    <%@ include file="/WEB-INF/views/layout/topbar.jspf" %>

    <div class="portal-content">
      <%@ include file="/WEB-INF/views/layout/flash.jspf" %>

      <section class="hero-banner card">
        <div>
          <div class="hero-eyebrow">Workflow Engine</div>
          <h2 class="hero-heading">Intelligent CRM Automations</h2>
          <p class="hero-desc">
            Configure live rule-based triggers, inspect condition logic, toggle active rules, and execute on-demand audits persisted in MySQL.
          </p>
        </div>
        <div class="hero-actions">
          <span class="badge badge-accent">${enabledCount} / ${rules.size()} Rules Active</span>
          <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-outline btn-sm">Dashboard</a>
        </div>
      </section>

      <section class="automation-grid" aria-label="Configured Automation Rules">
        <c:forEach var="rule" items="${rules}">
          <article class="card card-hover rule-card">
            <div>
              <div style="display: flex; align-items: flex-start; justify-content: space-between; gap: 10px; margin-bottom: 8px;">
                <h3 class="card-title"><c:out value="${rule.name}"/></h3>
                <span class="badge ${rule.enabled ? 'badge-active' : 'badge-neutral'}">
                  <span class="badge-dot"></span>${rule.enabled ? 'Enabled' : 'Paused'}
                </span>
              </div>
              <p class="card-subtitle" style="font-size: 13px; margin-bottom: 12px;"><c:out value="${rule.description}"/></p>
              <div class="rule-meta-row">
                <span class="code-pill">Trigger: <c:out value="${rule.triggerType}"/></span>
                <span class="badge badge-info"><c:out value="${rule.actionType}"/></span>
              </div>
              <div class="field-hint" style="margin-top: 10px;">
                Condition: <code><c:out value="${rule.conditionExpr}"/></code> &middot;
                Last Run: <strong><c:out value="${rule.formattedLastRunAt}"/></strong>
                <c:if test="${not empty rule.lastStatus}">
                  (<c:out value="${rule.lastStatus}"/>)
                </c:if>
              </div>
            </div>

            <div style="display: flex; align-items: center; justify-content: space-between; gap: 10px; padding-top: 12px; border-top: 1px solid var(--border); flex-wrap: wrap;">
              <form action="${pageContext.request.contextPath}/automations" method="post" style="display:inline;">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <input type="hidden" name="ruleId" value="${rule.id}">
                <input type="hidden" name="action" value="toggle">
                <input type="hidden" name="enabled" value="${not rule.enabled}">
                <button type="submit" class="btn btn-outline btn-sm">
                  ${rule.enabled ? 'Pause Rule' : 'Enable Rule'}
                </button>
              </form>

              <form action="${pageContext.request.contextPath}/automations" method="post" style="display:inline;">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <input type="hidden" name="ruleId" value="${rule.id}">
                <input type="hidden" name="action" value="run">
                <button type="submit" class="btn btn-primary btn-sm">Run Rule Now</button>
              </form>
            </div>
          </article>
        </c:forEach>
      </section>

      <!-- Execution History Timeline -->
      <section class="card">
        <div class="card-header">
          <div>
            <h3 class="card-title">Execution Audit History</h3>
            <p class="card-subtitle">Real MySQL logs of rule evaluations, results, and failure diagnostics</p>
          </div>
          <span class="badge badge-neutral">${runs.size()} Recent Run(s)</span>
        </div>

        <c:choose>
          <c:when test="${empty runs}">
            <div class="empty-state">
              No automation executions recorded yet. Create/update a customer or click "Run Rule Now" above.
            </div>
          </c:when>
          <c:otherwise>
            <div class="table-wrap">
              <table class="data-table">
                <thead>
                  <tr>
                    <th>Rule</th>
                    <th>Trigger</th>
                    <th>Target</th>
                    <th>Status</th>
                    <th>Result Summary</th>
                    <th>Executed At</th>
                  </tr>
                </thead>
                <tbody>
                  <c:forEach var="run" items="${runs}">
                    <tr>
                      <td><strong><c:out value="${run.ruleName}"/></strong></td>
                      <td><span class="code-pill"><c:out value="${run.triggerType}"/></span></td>
                      <td class="customer-sub"><c:out value="${run.targetRef}"/></td>
                      <td>
                        <span class="badge ${run.status eq 'SUCCESS' ? 'badge-active' : (run.status eq 'FAILED' ? 'badge-inactive' : 'badge-warning')}">
                          <span class="badge-dot"></span><c:out value="${run.status}"/>
                        </span>
                      </td>
                      <td>
                        <div><c:out value="${run.summary}"/></div>
                        <c:if test="${not empty run.errorMessage}">
                          <div class="field-error"><c:out value="${run.errorMessage}"/></div>
                        </c:if>
                      </td>
                      <td class="customer-sub"><c:out value="${run.formattedExecutedAt}"/></td>
                    </tr>
                  </c:forEach>
                </tbody>
              </table>
            </div>

            <div class="mobile-cards">
              <c:forEach var="run" items="${runs}">
                <div class="mobile-customer-card">
                  <div class="mobile-card-top">
                    <strong><c:out value="${run.ruleName}"/></strong>
                    <span class="badge ${run.status eq 'SUCCESS' ? 'badge-active' : (run.status eq 'FAILED' ? 'badge-inactive' : 'badge-warning')}">
                      <c:out value="${run.status}"/>
                    </span>
                  </div>
                  <div class="customer-sub"><c:out value="${run.triggerType}"/> &middot; <c:out value="${run.formattedExecutedAt}"/></div>
                  <div><c:out value="${run.summary}"/></div>
                </div>
              </c:forEach>
            </div>
          </c:otherwise>
        </c:choose>
      </section>
    </div>

    <%@ include file="/WEB-INF/views/layout/footer.jspf" %>
  </main>
</div>
