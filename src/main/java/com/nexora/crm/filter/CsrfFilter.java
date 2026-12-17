package com.nexora.crm.filter;

import com.nexora.crm.util.ValidationUtil;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Validates synchronizer CSRF tokens on all state-changing POST requests.
 */
@WebFilter(filterName = "CsrfFilter", urlPatterns = {"/*"})
public class CsrfFilter implements Filter {

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) servletRequest;
        HttpServletResponse resp = (HttpServletResponse) servletResponse;

        if (!"POST".equalsIgnoreCase(req.getMethod())) {
            chain.doFilter(req, resp);
            return;
        }

        String contextPath = req.getContextPath();
        String path = req.getRequestURI().substring(contextPath.length());

        if (!ValidationUtil.isValidCsrfToken(req)) {
            if ("/login".equals(path)) {
                resp.sendRedirect(contextPath + "/login?expired=true");
                return;
            }
            if ("/customer/login".equals(path)) {
                resp.sendRedirect(contextPath + "/customer/login?expired=true");
                return;
            }
            if ("/register".equals(path) || "/customer/register".equals(path)) {
                resp.sendRedirect(contextPath + "/register?expired=true");
                return;
            }
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid or expired security token. Please refresh and try again.");
            return;
        }

        chain.doFilter(req, resp);
    }
}
