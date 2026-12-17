<%@ include file="/WEB-INF/views/layout/head.jspf" %>
<body>
<div class="portal-shell">
  <%@ include file="/WEB-INF/views/layout/sidebar.jspf" %>

  <main class="portal-main">
    <%@ include file="/WEB-INF/views/layout/topbar.jspf" %>

    <div class="portal-content">
      <%@ include file="/WEB-INF/views/layout/flash.jspf" %>

      <c:url var="allUrl" value="/customers">
        <c:param name="q" value="${filter.query}"/>
        <c:param name="status" value="ALL"/>
        <c:param name="segment" value="${filter.segment}"/>
        <c:param name="sort" value="${filter.sortBy}"/>
        <c:param name="size" value="${pagedResult.pageSize}"/>
      </c:url>
      <c:url var="activeUrl" value="/customers">
        <c:param name="q" value="${filter.query}"/>
        <c:param name="status" value="ACTIVE"/>
        <c:param name="segment" value="${filter.segment}"/>
        <c:param name="sort" value="${filter.sortBy}"/>
        <c:param name="size" value="${pagedResult.pageSize}"/>
      </c:url>
      <c:url var="inactiveUrl" value="/customers">
        <c:param name="q" value="${filter.query}"/>
        <c:param name="status" value="INACTIVE"/>
        <c:param name="segment" value="${filter.segment}"/>
        <c:param name="sort" value="${filter.sortBy}"/>
        <c:param name="size" value="${pagedResult.pageSize}"/>
      </c:url>
      <c:url var="exportUrl" value="/customers/export">
        <c:param name="q" value="${filter.query}"/>
        <c:param name="status" value="${filter.status}"/>
        <c:param name="segment" value="${filter.segment}"/>
        <c:param name="sort" value="${filter.sortBy}"/>
      </c:url>

      <!-- Header -->
      <section class="hero-banner card">
        <div>
          <div class="hero-eyebrow">Customer Lifecycle Management</div>
          <h2 class="hero-heading">Customer Directory</h2>
          <p class="hero-desc">
            Search, segment, update status in bulk, or import/export CSV records &middot;
            <strong>${counts.totalCustomers}</strong> total customer(s).
          </p>
        </div>
        <div class="hero-actions">
          <a href="${pageContext.request.contextPath}/customers/import" class="btn btn-outline btn-sm">Import CSV</a>
          <a href="${exportUrl}" class="btn btn-outline btn-sm">Export CSV</a>
          <a href="${pageContext.request.contextPath}/customers/new" class="btn btn-primary btn-sm">Add Customer</a>
        </div>
      </section>

      <!-- Search & Multi-Filter Toolbar -->
      <section class="card toolbar-card">
        <form action="${pageContext.request.contextPath}/customers" method="get" class="filter-bar">
          <input type="hidden" name="status" value="<c:out value='${filter.status}'/>">

          <input type="text" name="q" class="form-control filter-search"
                 placeholder="Search name, email, mobile, code, or company..."
                 value="<c:out value='${filter.query}'/>">

          <select name="segment" class="form-control" onchange="this.form.submit()" aria-label="Filter by segment">
            <option value="ALL" ${filter.segment eq 'ALL' ? 'selected' : ''}>All Segments</option>
            <option value="ENTERPRISE" ${filter.segment eq 'ENTERPRISE' ? 'selected' : ''}>Enterprise</option>
            <option value="VIP" ${filter.segment eq 'VIP' ? 'selected' : ''}>VIP</option>
            <option value="SMB" ${filter.segment eq 'SMB' ? 'selected' : ''}>SMB</option>
            <option value="STANDARD" ${filter.segment eq 'STANDARD' ? 'selected' : ''}>Standard</option>
          </select>

          <select name="sort" class="form-control" onchange="this.form.submit()" aria-label="Sort customers">
            <option value="newest" ${filter.sortBy eq 'newest' ? 'selected' : ''}>Newest First</option>
            <option value="oldest" ${filter.sortBy eq 'oldest' ? 'selected' : ''}>Oldest First</option>
            <option value="name_asc" ${filter.sortBy eq 'name_asc' ? 'selected' : ''}>Name (A&ndash;Z)</option>
            <option value="name_desc" ${filter.sortBy eq 'name_desc' ? 'selected' : ''}>Name (Z&ndash;A)</option>
            <option value="status" ${filter.sortBy eq 'status' ? 'selected' : ''}>By Status</option>
          </select>

          <select name="size" class="form-control" onchange="this.form.submit()" aria-label="Rows per page">
            <option value="5" ${pagedResult.pageSize == 5 ? 'selected' : ''}>5 / page</option>
            <option value="8" ${pagedResult.pageSize == 8 ? 'selected' : ''}>8 / page</option>
            <option value="15" ${pagedResult.pageSize == 15 ? 'selected' : ''}>15 / page</option>
            <option value="25" ${pagedResult.pageSize == 25 ? 'selected' : ''}>25 / page</option>
          </select>

          <button type="submit" class="btn btn-primary btn-sm">Apply</button>
        </form>

        <div style="display: flex; align-items: center; justify-content: space-between; gap: 10px; flex-wrap: wrap; margin-top: 12px; padding-top: 12px; border-top: 1px solid var(--border);">
          <div style="display: flex; gap: 8px; flex-wrap: wrap;" role="group" aria-label="Status Filter">
            <a href="${allUrl}" class="btn btn-sm ${filter.status eq 'ALL' ? 'btn-primary' : 'btn-outline'}">All (${counts.totalCustomers})</a>
            <a href="${activeUrl}" class="btn btn-sm ${filter.status eq 'ACTIVE' ? 'btn-primary' : 'btn-outline'}">Active (${counts.activeCustomers})</a>
            <a href="${inactiveUrl}" class="btn btn-sm ${filter.status eq 'INACTIVE' ? 'btn-primary' : 'btn-outline'}">Inactive (${counts.inactiveCustomers})</a>
          </div>
          <c:if test="${filter.hasQuery() or filter.hasStatusFilter() or filter.hasSegmentFilter()}">
            <a href="${pageContext.request.contextPath}/customers" class="btn btn-ghost btn-sm">Reset Filters</a>
          </c:if>
        </div>
      </section>

      <!-- Bulk Action Bar (Shown when checkboxes checked) -->
      <form id="bulkActionBar" action="${pageContext.request.contextPath}/customers/bulk-status" method="post" class="bulk-action-bar">
        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
        <div id="bulkSelectedInputs"></div>
        <div style="font-size: 13.5px; font-weight: 600;">
          <strong id="bulkSelectedCount">0</strong> customer(s) selected
        </div>
        <div style="display: flex; gap: 8px; flex-wrap: wrap;">
          <button type="submit" name="targetStatus" value="ACTIVE" class="btn btn-accent btn-sm">Activate Selected</button>
          <button type="submit" name="targetStatus" value="INACTIVE" class="btn btn-outline btn-sm">Deactivate Selected</button>
        </div>
      </form>

      <!-- Directory Table & Mobile Cards -->
      <section class="card">
        <c:choose>
          <c:when test="${empty customers}">
            <div class="empty-state">
              <c:choose>
                <c:when test="${counts.totalCustomers == 0}">
                  No customers yet. Add your first customer or import a CSV to get started.
                </c:when>
                <c:otherwise>
                  No customer records matched your current filter criteria.
                </c:otherwise>
              </c:choose>
            </div>
          </c:when>
          <c:otherwise>
            <div class="table-wrap">
              <table class="data-table">
                <thead>
                  <tr>
                    <th style="width: 36px;"><input type="checkbox" id="selectAllCustomers" aria-label="Select all customers on page"></th>
                    <th>Customer</th>
                    <th>Contact</th>
                    <th>Segment</th>
                    <th>Status</th>
                    <th>Registered</th>
                    <th style="text-align: right;">Actions</th>
                  </tr>
                </thead>
                <tbody>
                  <c:forEach var="c" items="${customers}">
                    <tr>
                      <td>
                        <input type="checkbox" class="customer-select-cb" value="${c.id}" aria-label="Select ${c.fullName}">
                      </td>
                      <td>
                        <div class="customer-cell">
                          <div class="avatar-circle"><c:out value="${c.initials}"/></div>
                          <div style="min-width: 0;">
                            <div class="customer-name"><c:out value="${c.fullName}"/></div>
                            <div class="customer-sub">
                              <span class="code-pill">${c.customerCode}</span>
                              <c:if test="${not empty c.company}">
                                &middot; <c:out value="${c.company}"/>
                              </c:if>
                            </div>
                          </div>
                        </div>
                      </td>
                      <td>
                        <div style="font-weight: 500;"><c:out value="${c.email}"/></div>
                        <div class="customer-sub"><c:out value="${c.mobile}"/></div>
                      </td>
                      <td>
                        <span class="badge badge-neutral"><c:out value="${c.segment}"/></span>
                      </td>
                      <td>
                        <span class="badge ${c.activeStatus ? 'badge-active' : 'badge-inactive'}">
                          <span class="badge-dot"></span><c:out value="${c.status}"/>
                        </span>
                      </td>
                      <td class="customer-sub"><c:out value="${c.formattedCreatedDate}"/></td>
                      <td>
                        <div class="table-actions">
                          <a href="${pageContext.request.contextPath}/customers/view?id=${c.id}" class="btn btn-outline btn-sm">View</a>
                          <a href="${pageContext.request.contextPath}/customers/edit?id=${c.id}" class="btn btn-outline btn-sm">Edit</a>
                          <form action="${pageContext.request.contextPath}/customers/status" method="post" style="display:inline;">
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="id" value="${c.id}">
                            <input type="hidden" name="status" value="${c.activeStatus ? 'INACTIVE' : 'ACTIVE'}">
                            <button type="submit" class="btn btn-ghost btn-sm">${c.activeStatus ? 'Deactivate' : 'Activate'}</button>
                          </form>
                          <form action="${pageContext.request.contextPath}/customers/delete" method="post" style="display:inline;"
                                data-confirm-title="Delete Customer"
                                data-confirm-message="Permanently delete ${c.fullName} (${c.customerCode})?"
                                data-confirm-label="Delete">
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="id" value="${c.id}">
                            <button type="submit" class="btn btn-danger btn-sm">Delete</button>
                          </form>
                        </div>
                      </td>
                    </tr>
                  </c:forEach>
                </tbody>
              </table>
            </div>

            <div class="mobile-cards">
              <c:forEach var="c" items="${customers}">
                <article class="mobile-customer-card">
                  <div class="mobile-card-top">
                    <div class="customer-cell">
                      <input type="checkbox" class="customer-select-cb" value="${c.id}" aria-label="Select ${c.fullName}">
                      <div class="avatar-circle"><c:out value="${c.initials}"/></div>
                      <div style="min-width: 0;">
                        <div class="customer-name"><c:out value="${c.fullName}"/></div>
                        <div class="customer-sub"><span class="code-pill">${c.customerCode}</span> &middot; <c:out value="${c.segment}"/></div>
                      </div>
                    </div>
                    <span class="badge ${c.activeStatus ? 'badge-active' : 'badge-inactive'}"><c:out value="${c.status}"/></span>
                  </div>
                  <div class="mobile-card-meta">
                    <div><strong>Email:</strong> <c:out value="${c.email}"/></div>
                    <div><strong>Mobile:</strong> <c:out value="${c.mobile}"/></div>
                    <c:if test="${not empty c.company}">
                      <div><strong>Company:</strong> <c:out value="${c.company}"/></div>
                    </c:if>
                    <div><strong>Joined:</strong> <c:out value="${c.formattedCreatedDate}"/></div>
                  </div>
                  <div class="mobile-card-actions">
                    <a href="${pageContext.request.contextPath}/customers/view?id=${c.id}" class="btn btn-outline btn-sm">View</a>
                    <a href="${pageContext.request.contextPath}/customers/edit?id=${c.id}" class="btn btn-outline btn-sm">Edit</a>
                    <form action="${pageContext.request.contextPath}/customers/status" method="post" style="display:inline;">
                      <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                      <input type="hidden" name="id" value="${c.id}">
                      <input type="hidden" name="status" value="${c.activeStatus ? 'INACTIVE' : 'ACTIVE'}">
                      <button type="submit" class="btn btn-ghost btn-sm">${c.activeStatus ? 'Deactivate' : 'Activate'}</button>
                    </form>
                  </div>
                </article>
              </c:forEach>
            </div>

            <!-- Pagination Footer -->
            <div class="pagination-bar">
              <div style="font-size: 13px; color: var(--text-muted);">
                Showing <strong>${pagedResult.startItem}</strong>&ndash;<strong>${pagedResult.endItem}</strong> of
                <strong>${pagedResult.totalItems}</strong> &middot;
                Page ${pagedResult.page} of ${pagedResult.totalPages}
              </div>

              <div class="pagination-links">
                <c:if test="${pagedResult.hasPrevious}">
                  <c:url var="prevUrl" value="/customers">
                    <c:param name="q" value="${filter.query}"/>
                    <c:param name="status" value="${filter.status}"/>
                    <c:param name="segment" value="${filter.segment}"/>
                    <c:param name="sort" value="${filter.sortBy}"/>
                    <c:param name="size" value="${pagedResult.pageSize}"/>
                    <c:param name="page" value="${pagedResult.page - 1}"/>
                  </c:url>
                  <a href="${prevUrl}" class="btn btn-outline btn-sm">Previous</a>
                </c:if>

                <c:forEach var="p" begin="1" end="${pagedResult.totalPages}">
                  <c:url var="pageUrl" value="/customers">
                    <c:param name="q" value="${filter.query}"/>
                    <c:param name="status" value="${filter.status}"/>
                    <c:param name="segment" value="${filter.segment}"/>
                    <c:param name="sort" value="${filter.sortBy}"/>
                    <c:param name="size" value="${pagedResult.pageSize}"/>
                    <c:param name="page" value="${p}"/>
                  </c:url>
                  <a href="${pageUrl}" class="btn btn-sm ${p == pagedResult.page ? 'btn-primary' : 'btn-outline'}">${p}</a>
                </c:forEach>

                <c:if test="${pagedResult.hasNext}">
                  <c:url var="nextUrl" value="/customers">
                    <c:param name="q" value="${filter.query}"/>
                    <c:param name="status" value="${filter.status}"/>
                    <c:param name="segment" value="${filter.segment}"/>
                    <c:param name="sort" value="${filter.sortBy}"/>
                    <c:param name="size" value="${pagedResult.pageSize}"/>
                    <c:param name="page" value="${pagedResult.page + 1}"/>
                  </c:url>
                  <a href="${nextUrl}" class="btn btn-outline btn-sm">Next</a>
                </c:if>
              </div>
            </div>
          </c:otherwise>
        </c:choose>
      </section>
    </div>

    <%@ include file="/WEB-INF/views/layout/footer.jspf" %>
  </main>
</div>
