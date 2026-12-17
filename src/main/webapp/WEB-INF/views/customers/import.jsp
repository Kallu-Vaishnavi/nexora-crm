<%@ include file="/WEB-INF/views/layout/head.jspf" %>
<body>
<div class="portal-shell">
  <%@ include file="/WEB-INF/views/layout/sidebar.jspf" %>

  <main class="portal-main">
    <%@ include file="/WEB-INF/views/layout/topbar.jspf" %>

    <div class="portal-content" style="max-width: 1080px;">
      <%@ include file="/WEB-INF/views/layout/flash.jspf" %>

      <section class="hero-banner card">
        <div>
          <div class="hero-eyebrow">Data Onboarding</div>
          <h2 class="hero-heading">CSV Customer Import &amp; Validation</h2>
          <p class="hero-desc">
            Upload a <code>.csv</code> file or paste CSV lines. Every row is checked for valid fields and MySQL duplicates before importing.
          </p>
        </div>
        <div class="hero-actions">
          <a href="${pageContext.request.contextPath}/customers" class="btn btn-outline btn-sm">Back to Directory</a>
        </div>
      </section>

      <c:if test="${not empty errorMessage}">
        <div class="alert alert-danger" role="alert">
          <span><c:out value="${errorMessage}"/></span>
        </div>
      </c:if>

      <section class="card card-pad" style="margin-bottom: 20px;">
        <form action="${pageContext.request.contextPath}/customers/import?_csrf=${sessionScope.csrfToken}"
              method="post"
              enctype="multipart/form-data">
          <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

          <div id="csvDropzone" class="csv-dropzone" style="margin-bottom: 16px;">
            <strong style="display: block; font-size: 14px; margin-bottom: 4px;">Drop CSV file here or click to browse</strong>
            <span id="csvSelectedFile" class="field-hint">
              Expected columns: <code>Full Name,Email,Mobile,Company,Address,Segment,Status,Notes</code>
            </span>
            <input type="file" id="csvFileInput" name="csvFile" accept=".csv,text/csv" style="display: none;">
          </div>

          <div class="form-group">
            <label class="form-label" for="rawCsvInput">CSV Content</label>
            <textarea id="rawCsvInput" name="rawCsv" rows="6" class="form-control"
                      placeholder="Full Name,Email,Mobile,Company,Address,Segment,Status,Notes"><c:out value="${rawCsv}"/></textarea>
          </div>

          <div class="form-actions">
            <button type="submit" name="importAction" value="preview" class="btn btn-outline">Validate &amp; Preview Rows</button>
            <c:if test="${not empty preview and preview.validCount > 0}">
              <button type="submit" name="importAction" value="commit" class="btn btn-primary">
                Import ${preview.validCount} Valid Row(s)
              </button>
            </c:if>
          </div>
        </form>
      </section>

      <c:if test="${not empty preview}">
        <section class="card">
          <div class="card-header">
            <div>
              <h3 class="card-title">Validation Preview</h3>
              <p class="card-subtitle">
                Parsed <strong>${preview.totalRows}</strong> row(s):
                <strong style="color: var(--success-text);">${preview.validCount} valid</strong>,
                <strong style="color: var(--danger-text);">${preview.errorCount} with issues</strong>.
              </p>
            </div>
            <span class="badge ${preview.errorCount == 0 ? 'badge-active' : 'badge-warning'}">
              ${preview.validCount} Ready to Import
            </span>
          </div>

          <div class="table-wrap">
            <table class="data-table">
              <thead>
                <tr>
                  <th>Row</th>
                  <th>Customer</th>
                  <th>Contact</th>
                  <th>Segment</th>
                  <th>Validation Status</th>
                </tr>
              </thead>
              <tbody>
                <c:forEach var="r" items="${preview.rows}">
                  <tr>
                    <td><span class="code-pill">#${r.rowNumber}</span></td>
                    <td>
                      <div class="customer-name"><c:out value="${r.customer.fullName}"/></div>
                      <div class="customer-sub"><c:out value="${r.customer.company}"/></div>
                    </td>
                    <td>
                      <div><c:out value="${r.customer.email}"/></div>
                      <div class="customer-sub"><c:out value="${r.customer.mobile}"/></div>
                    </td>
                    <td><span class="badge badge-neutral"><c:out value="${r.customer.segment}"/></span></td>
                    <td>
                      <c:choose>
                        <c:when test="${r.valid}">
                          <span class="badge badge-active"><span class="badge-dot"></span>Valid &amp; Unique</span>
                        </c:when>
                        <c:otherwise>
                          <span class="badge badge-inactive"><span class="badge-dot"></span><c:out value="${r.errorMessage}"/></span>
                        </c:otherwise>
                      </c:choose>
                    </td>
                  </tr>
                </c:forEach>
              </tbody>
            </table>
          </div>

          <div class="mobile-cards">
            <c:forEach var="r" items="${preview.rows}">
              <div class="mobile-customer-card">
                <div class="mobile-card-top">
                  <strong>#<c:out value="${r.rowNumber}"/> &middot; <c:out value="${r.customer.fullName}"/></strong>
                  <span class="badge ${r.valid ? 'badge-active' : 'badge-inactive'}">${r.valid ? 'Valid' : 'Error'}</span>
                </div>
                <div class="customer-sub"><c:out value="${r.customer.email}"/> &middot; <c:out value="${r.customer.mobile}"/></div>
                <c:if test="${not r.valid}">
                  <div class="field-error"><c:out value="${r.errorMessage}"/></div>
                </c:if>
              </div>
            </c:forEach>
          </div>
        </section>
      </c:if>
    </div>

    <%@ include file="/WEB-INF/views/layout/footer.jspf" %>
  </main>
</div>
