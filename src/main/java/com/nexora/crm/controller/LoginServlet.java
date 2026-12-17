package com.nexora.crm.controller;

import com.nexora.crm.dao.DataAccessException;
import com.nexora.crm.filter.AuthFilter;
import com.nexora.crm.model.AdminUser;
import com.nexora.crm.service.AuthService;
import com.nexora.crm.service.AuthServiceImpl;
import com.nexora.crm.service.ServiceException;
import com.nexora.crm.service.SettingsService;
import com.nexora.crm.service.SettingsServiceImpl;
import com.nexora.crm.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet(name = "LoginServlet", urlPatterns = {"/login"})
public class LoginServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;
    private final AuthService authService = new AuthServiceImpl();
    private final SettingsService settingsService = new SettingsServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession existing = req.getSession(false);
        if (existing != null && existing.getAttribute(AuthFilter.SESSION_ADMIN_KEY) instanceof AdminUser) {
            resp.sendRedirect(req.getContextPath() + "/dashboard");
            return;
        }

        HttpSession session = req.getSession(true);
        ValidationUtil.getOrCreateCsrfToken(session);

        if ("true".equals(req.getParameter("loggedOut"))) {
            req.setAttribute("infoMessage", "You have been signed out safely.");
        } else if ("true".equals(req.getParameter("expired"))) {
            req.setAttribute("errorMessage", "Your session expired. Please sign in again.");
        }

        populateLoginMetadata(req);
        req.setAttribute("pageTitle", "Admin Sign In");
        forward(req, resp, "auth/login.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = req.getParameter("username");
        String password = req.getParameter("password");

        try {
            AdminUser admin = authService.login(username, password);

            HttpSession session = req.getSession(true);
            session.removeAttribute(AuthFilter.SESSION_CUSTOMER_KEY);
            req.changeSessionId();
            session.setAttribute(AuthFilter.SESSION_ADMIN_KEY, admin);
            ValidationUtil.getOrCreateCsrfToken(session);

            setFlash(req, "success", "Welcome back, " + admin.getFullName() + ".");
            resp.sendRedirect(req.getContextPath() + "/dashboard");
        } catch (ServiceException e) {
            req.setAttribute("username", ValidationUtil.trimToEmpty(username));
            req.setAttribute("errorMessage", e.getMessage());
            populateLoginMetadata(req);
            req.setAttribute("pageTitle", "Admin Sign In");
            forward(req, resp, "auth/login.jsp");
        } catch (DataAccessException e) {
            req.setAttribute("username", ValidationUtil.trimToEmpty(username));
            req.setAttribute("errorMessage", "Database connection unavailable. Please verify MySQL is running and check db.properties.");
            req.setAttribute("pageTitle", "Admin Sign In");
            forward(req, resp, "auth/login.jsp");
        }
    }

    private void populateLoginMetadata(HttpServletRequest req) {
        try {
            req.setAttribute("allowRegistration", settingsService.isCustomerRegistrationAllowed());
        } catch (DataAccessException ignored) {
            req.setAttribute("allowRegistration", true);
        }
    }
}
