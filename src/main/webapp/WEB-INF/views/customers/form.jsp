<%@ include file="/WEB-INF/views/layout/head.jspf" %>
<body>
<div class="portal-shell">
  <%@ include file="/WEB-INF/views/layout/sidebar.jspf" %>

  <main class="portal-main">
    <%@ include file="/WEB-INF/views/layout/topbar.jspf" %>

    <div class="portal-content" style="max-width: 920px;">
      <%@ include file="/WEB-INF/views/layout/flash.jspf" %>

      <section class="card">
        <div class="card-header">
          <div>
            <h2 class="card-title">
              <c:choose>
                <c:when test="${mode eq 'edit'}">Edit Customer Profile</c:when>
                <c:otherwise>Register New Customer</c:otherwise>
              </c:choose>
            </h2>
            <p class="card-subtitle">
              <c:choose>
                <c:when test="${mode eq 'edit'}">
                  Customer Code: <span class="code-pill"><c:out value="${customer.customerCode}"/></span>
                </c:when>
                <c:otherwise>Fields marked with * are validated server-side with automatic business segmentation.</c:otherwise>
              </c:choose>
            </p>
          </div>
          <a href="${pageContext.request.contextPath}/customers" class="btn btn-outline btn-sm">Back to Directory</a>
        </div>

        <div class="card-pad">
          <c:if test="${not empty errorMessage}">
            <div class="alert alert-danger" role="alert">
              <span><c:out value="${errorMessage}"/></span>
            </div>
          </c:if>

          <form action="${pageContext.request.contextPath}/customers/save" method="post" novalidate>
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
            <c:if test="${mode eq 'edit'}">
              <input type="hidden" name="id" value="${customer.id}">
              <input type="hidden" name="customerCode" value="<c:out value='${customer.customerCode}'/>">
            </c:if>

            <div class="form-grid">
              <div class="form-group">
                <label class="form-label" for="fullName">Full Name *</label>
                <input id="fullName" name="fullName" type="text"
                       class="form-control ${not empty fieldErrors['fullName'] ? 'is-invalid' : ''}"
                       placeholder="Enter full name"
                       value="<c:out value='${customer.fullName}'/>" required maxlength="120">
                <c:if test="${not empty fieldErrors['fullName']}">
                  <span class="field-error"><c:out value="${fieldErrors['fullName']}"/></span>
                </c:if>
              </div>

              <div class="form-group">
                <label class="form-label" for="email">Email Address *</label>
                <input id="email" name="email" type="email"
                       class="form-control ${not empty fieldErrors['email'] ? 'is-invalid' : ''}"
                       placeholder="Enter email address"
                       value="<c:out value='${customer.email}'/>" required maxlength="150">
                <c:if test="${not empty fieldErrors['email']}">
                  <span class="field-error"><c:out value="${fieldErrors['email']}"/></span>
                </c:if>
              </div>

              <div class="form-group">
                <label class="form-label" for="mobile">Mobile Number *</label>
                <input id="mobile" name="mobile" type="tel"
                       class="form-control ${not empty fieldErrors['mobile'] ? 'is-invalid' : ''}"
                       placeholder="+91 98000 00000"
                       value="<c:out value='${customer.mobile}'/>" required maxlength="25">
                <c:if test="${not empty fieldErrors['mobile']}">
                  <span class="field-error"><c:out value="${fieldErrors['mobile']}"/></span>
                </c:if>
              </div>

              <div class="form-group">
                <label class="form-label" for="company">Company / Organization</label>
                <input id="company" name="company" type="text"
                       class="form-control ${not empty fieldErrors['company'] ? 'is-invalid' : ''}"
                       placeholder="Optional organization"
                       value="<c:out value='${customer.company}'/>" maxlength="120">
                <c:if test="${not empty fieldErrors['company']}">
                  <span class="field-error"><c:out value="${fieldErrors['company']}"/></span>
                </c:if>
              </div>

              <div class="form-group">
                <label class="form-label" for="segment">Customer Segment</label>
                <select id="segment" name="segment" class="form-control">
                  <option value="STANDARD" ${customer.segment eq 'STANDARD' ? 'selected' : ''}>Standard (Auto-classified if company set)</option>
                  <option value="SMB" ${customer.segment eq 'SMB' ? 'selected' : ''}>SMB</option>
                  <option value="ENTERPRISE" ${customer.segment eq 'ENTERPRISE' ? 'selected' : ''}>Enterprise</option>
                  <option value="VIP" ${customer.segment eq 'VIP' ? 'selected' : ''}>VIP</option>
                </select>
              </div>

              <div class="form-group">
                <label class="form-label" for="status">Account Status *</label>
                <select id="status" name="status" class="form-control">
                  <option value="ACTIVE" ${customer.status ne 'INACTIVE' ? 'selected' : ''}>ACTIVE</option>
                  <option value="INACTIVE" ${customer.status eq 'INACTIVE' ? 'selected' : ''}>INACTIVE</option>
                </select>
              </div>

              <div class="form-group full-span">
                <label class="form-label" for="address">Complete Address *</label>
                <textarea id="address" name="address" rows="2"
                          class="form-control ${not empty fieldErrors['address'] ? 'is-invalid' : ''}"
                          placeholder="Street, city, state, postal code"
                          required maxlength="500"><c:out value="${customer.address}"/></textarea>
                <c:if test="${not empty fieldErrors['address']}">
                  <span class="field-error"><c:out value="${fieldErrors['address']}"/></span>
                </c:if>
              </div>

              <div class="form-group">
                <label class="form-label" for="portalPassword">
                  <c:choose>
                    <c:when test="${mode eq 'edit'}">Reset Portal Password</c:when>
                    <c:otherwise>Customer Portal Password</c:otherwise>
                  </c:choose>
                </label>
                <input id="portalPassword" name="portalPassword" type="password"
                       class="form-control ${not empty fieldErrors['portalPassword'] ? 'is-invalid' : ''}"
                       placeholder="Optional (min 8 chars)">
                <c:if test="${not empty fieldErrors['portalPassword']}">
                  <span class="field-error"><c:out value="${fieldErrors['portalPassword']}"/></span>
                </c:if>
              </div>

              <div class="form-group">
                <label class="form-label" for="notes">Account Notes</label>
                <input id="notes" name="notes" type="text"
                       class="form-control ${not empty fieldErrors['notes'] ? 'is-invalid' : ''}"
                       placeholder="Optional CRM notes"
                       value="<c:out value='${customer.notes}'/>" maxlength="500">
                <c:if test="${not empty fieldErrors['notes']}">
                  <span class="field-error"><c:out value="${fieldErrors['notes']}"/></span>
                </c:if>
              </div>
            </div>

            <div class="form-actions">
              <a href="${pageContext.request.contextPath}/customers" class="btn btn-outline">Cancel</a>
              <button type="submit" class="btn btn-primary">
                <c:choose>
                  <c:when test="${mode eq 'edit'}">Save Changes</c:when>
                  <c:otherwise>Create Customer</c:otherwise>
                </c:choose>
              </button>
            </div>
          </form>
        </div>
      </section>
    </div>

    <%@ include file="/WEB-INF/views/layout/footer.jspf" %>
  </main>
</div>
