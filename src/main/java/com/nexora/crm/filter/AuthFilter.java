package com.nexora.crm.filter;

import com.nexora.crm.dao.CustomerDAO;
import com.nexora.crm.dao.CustomerDAOImpl;
import com.nexora.crm.model.AdminUser;
import com.nexora.crm.model.Customer;
import com.nexora.crm.util.ValidationUtil;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Optional;

/**
 * Enforces role-based server-side authentication, active-status checks for customers,
 * and security headers across Admin and Customer portals.
 */
@WebFilter(filterName = "AuthFilter", urlPatterns = {"/*"})
public class AuthFilter implements Filter {

    public static final String SESSION_ADMIN_KEY = "loggedInAdmin";
    public static final String SESSION_CUSTOMER_KEY = "loggedInCustomer";

    private final CustomerDAO customerDAO = new CustomerDAOImpl();

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) servletRequest;
        HttpServletResponse resp = (HttpServletResponse) servletResponse;

        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        String contextPath = req.getContextPath();
        String uri = req.getRequestURI();
        String path = uri.substring(contextPath.length());

        if (path.startsWith("/assets/") || "/favicon.ico".equals(path)) {
            chain.doFilter(req, resp);
            return;
        }

        resp.setHeader("X-Content-Type-Options", "nosniff");
        resp.setHeader("X-Frame-Options", "SAMEORIGIN");
        resp.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");

        if (isPublicPath(path)) {
            chain.doFilter(req, resp);
            return;
        }

        HttpSession session = req.getSession(false);
        AdminUser admin = (session != null && session.getAttribute(SESSION_ADMIN_KEY) instanceof AdminUser a) ? a : null;
        Customer customer = (session != null && session.getAttribute(SESSION_CUSTOMER_KEY) instanceof Customer c) ? c : null;

        boolean isCustomerPortalRoute = path.equals("/customer") || path.startsWith("/customer/");

        if (isCustomerPortalRoute) {
            if (customer == null) {
                if (admin != null && admin.isActive()) {
                    resp.sendRedirect(contextPath + "/dashboard");
                } else {
                    resp.sendRedirect(contextPath + "/customer/login");
                }
                return;
            }

            // Re-verify live account status from MySQL so deactivated customers cannot bypass restrictions
            Optional<Customer> liveOpt = customerDAO.findById(customer.getId());
            if (liveOpt.isEmpty() || !liveOpt.get().isActiveStatus()) {
                session.invalidate();
                resp.sendRedirect(contextPath + "/customer/login?inactive=true");
                return;
            }
            session.setAttribute(SESSION_CUSTOMER_KEY, liveOpt.get());

            applyNoCacheHeaders(resp);
            ValidationUtil.getOrCreateCsrfToken(session);
            chain.doFilter(req, resp);
            return;
        }

        // Admin Portal Routes
        if (admin == null || !admin.isActive()) {
            if (customer != null) {
                // Customers must never access administrator routes
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Administrator privileges are required to access this page.");
                return;
            }
            resp.sendRedirect(contextPath + "/login");
            return;
        }

        applyNoCacheHeaders(resp);
        ValidationUtil.getOrCreateCsrfToken(session);
        chain.doFilter(req, resp);
    }

    private boolean isPublicPath(String path) {
        return "/login".equals(path)
                || "/logout".equals(path)
                || "/register".equals(path)
                || "/customer/login".equals(path)
                || "/customer/register".equals(path)
                || "/customer/logout".equals(path)
                || "/index.jsp".equals(path)
                || "/".equals(path)
                || "".equals(path);
    }

    private void applyNoCacheHeaders(HttpServletResponse resp) {
        resp.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0");
        resp.setHeader("Pragma", "no-cache");
        resp.setDateHeader("Expires", 0);
    }
}
