package com.nexora.crm.controller;

import com.nexora.crm.filter.AuthFilter;
import com.nexora.crm.model.AdminUser;
import com.nexora.crm.service.AuthService;
import com.nexora.crm.service.AuthServiceImpl;
import com.nexora.crm.service.ServiceException;
import com.nexora.crm.service.SettingsService;
import com.nexora.crm.service.SettingsServiceImpl;
import com.nexora.crm.util.DBConnectionUtil;
import com.nexora.crm.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet(name = "SettingsServlet", urlPatterns = {"/settings"})
public class SettingsServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;
    private final AuthService authService = new AuthServiceImpl();
    private final SettingsService settingsService = new SettingsServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        populateDiagnostics(req);
        req.setAttribute("activeNav", "settings");
        req.setAttribute("pageTitle", "Settings & Profile");
        forward(req, resp, "settings.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        AdminUser admin = session != null ? (AdminUser) session.getAttribute(AuthFilter.SESSION_ADMIN_KEY) : null;
        if (admin == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String action = ValidationUtil.trimToEmpty(req.getParameter("action"));

        try {
            switch (action) {
                case "updateProfile" -> {
                    AdminUser updated = authService.updateProfile(
                            admin.getId(),
                            req.getParameter("fullName"),
                            req.getParameter("email")
                    );
                    session.setAttribute(AuthFilter.SESSION_ADMIN_KEY, updated);
                    setFlash(req, "success", "Administrator profile updated successfully.");
                }
                case "updateAppSettings" -> {
                    String companyName = req.getParameter("companyName");
                    String supportEmail = req.getParameter("supportEmail");
                    boolean allowReg = "true".equalsIgnoreCase(req.getParameter("allowRegistration"))
                            || "on".equalsIgnoreCase(req.getParameter("allowRegistration"));
                    Integer pageSizeVal = ValidationUtil.parsePositiveInt(req.getParameter("defaultPageSize"));
                    int pageSize = pageSizeVal != null ? pageSizeVal : 8;
                    settingsService.updateApplicationSettings(companyName, supportEmail, allowReg, pageSize);
                    setFlash(req, "success", "Application settings saved to database.");
                }
                default -> {
                    authService.changePassword(
                            admin.getId(),
                            req.getParameter("currentPassword"),
                            req.getParameter("newPassword"),
                            req.getParameter("confirmPassword")
                    );
                    setFlash(req, "success", "Administrator password updated successfully.");
                }
            }
            resp.sendRedirect(req.getContextPath() + "/settings");
        } catch (ServiceException e) {
            populateDiagnostics(req);
            req.setAttribute("errorMessage", e.getMessage());
            req.setAttribute("fieldErrors", e.getFieldErrors());
            req.setAttribute("activeNav", "settings");
            req.setAttribute("pageTitle", "Settings & Profile");
            forward(req, resp, "settings.jsp");
        }
    }

    private void populateDiagnostics(HttpServletRequest req) {
        String dbError = DBConnectionUtil.testConnection();
        req.setAttribute("dbConnected", dbError == null);
        req.setAttribute("dbStatusMessage", dbError == null ? "Connected to MySQL 8.0 (" + DBConnectionUtil.getDatabaseName() + ")" : dbError);
        req.setAttribute("dbHost", DBConnectionUtil.getHost());
        req.setAttribute("dbPort", DBConnectionUtil.getPort());
        req.setAttribute("dbName", DBConnectionUtil.getDatabaseName());
        req.setAttribute("dbUser", DBConnectionUtil.getUsername());
        req.setAttribute("appSettings", settingsService.getAllSettings());
    }
}
