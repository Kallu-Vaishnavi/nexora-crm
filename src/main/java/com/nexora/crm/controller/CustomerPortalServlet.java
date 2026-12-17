package com.nexora.crm.controller;

import com.nexora.crm.filter.AuthFilter;
import com.nexora.crm.model.ActivityLog;
import com.nexora.crm.model.Customer;
import com.nexora.crm.service.CustomerPortalService;
import com.nexora.crm.service.CustomerPortalServiceImpl;
import com.nexora.crm.service.ServiceException;
import com.nexora.crm.service.SettingsService;
import com.nexora.crm.service.SettingsServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "CustomerPortalServlet", urlPatterns = {"/customer/dashboard", "/customer/profile", "/customer/password"})
public class CustomerPortalServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;
    private final CustomerPortalService portalService = new CustomerPortalServiceImpl();
    private final SettingsService settingsService = new SettingsServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Customer customer = getSessionCustomer(req);
        if (customer == null) {
            resp.sendRedirect(req.getContextPath() + "/customer/login");
            return;
        }

        String path = req.getRequestURI().substring(req.getContextPath().length());
        req.setAttribute("customer", customer);
        req.setAttribute("supportEmail", settingsService.getAllSettings().getOrDefault("support_email", "support@nexoracrm.com"));

        if ("/customer/profile".equals(path) || "/customer/password".equals(path)) {
            req.setAttribute("activeNav", "customer-profile");
            req.setAttribute("pageTitle", "My Profile & Security");
            forward(req, resp, "customer/profile.jsp");
        } else {
            List<ActivityLog> activities = portalService.getOwnActivities(customer.getId(), 10);
            req.setAttribute("activities", activities);
            req.setAttribute("activeNav", "customer-dashboard");
            req.setAttribute("pageTitle", "Customer Overview");
            forward(req, resp, "customer/dashboard.jsp");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Customer customer = getSessionCustomer(req);
        if (customer == null) {
            resp.sendRedirect(req.getContextPath() + "/customer/login");
            return;
        }

        String path = req.getRequestURI().substring(req.getContextPath().length());
        if ("/customer/password".equals(path)) {
            handleChangePassword(req, resp, customer);
        } else {
            handleUpdateProfile(req, resp, customer);
        }
    }

    private void handleUpdateProfile(HttpServletRequest req, HttpServletResponse resp, Customer sessionCustomer)
            throws ServletException, IOException {
        String fullName = req.getParameter("fullName");
        String email = req.getParameter("email");
        String mobile = req.getParameter("mobile");
        String company = req.getParameter("company");
        String address = req.getParameter("address");

        try {
            Customer updated = portalService.updateOwnProfile(
                    sessionCustomer.getId(), fullName, email, mobile, company, address);
            req.getSession(false).setAttribute(AuthFilter.SESSION_CUSTOMER_KEY, updated);
            setFlash(req, "success", "Your profile information has been updated.");
            resp.sendRedirect(req.getContextPath() + "/customer/profile");
        } catch (ServiceException e) {
            Customer draft = new Customer();
            draft.setId(sessionCustomer.getId());
            draft.setCustomerCode(sessionCustomer.getCustomerCode());
            draft.setStatus(sessionCustomer.getStatus());
            draft.setCreatedAt(sessionCustomer.getCreatedAt());
            draft.setFullName(fullName);
            draft.setEmail(email);
            draft.setMobile(mobile);
            draft.setCompany(company);
            draft.setAddress(address);

            req.setAttribute("customer", draft);
            req.setAttribute("errorMessage", e.getMessage());
            req.setAttribute("fieldErrors", e.getFieldErrors());
            req.setAttribute("activeNav", "customer-profile");
            req.setAttribute("pageTitle", "My Profile & Security");
            forward(req, resp, "customer/profile.jsp");
        }
    }

    private void handleChangePassword(HttpServletRequest req, HttpServletResponse resp, Customer sessionCustomer)
            throws ServletException, IOException {
        try {
            portalService.changeOwnPassword(
                    sessionCustomer.getId(),
                    req.getParameter("currentPassword"),
                    req.getParameter("newPassword"),
                    req.getParameter("confirmPassword")
            );
            setFlash(req, "success", "Your portal password has been changed.");
            resp.sendRedirect(req.getContextPath() + "/customer/profile");
        } catch (ServiceException e) {
            req.setAttribute("customer", sessionCustomer);
            req.setAttribute("passwordErrorMessage", e.getMessage());
            req.setAttribute("activeNav", "customer-profile");
            req.setAttribute("pageTitle", "My Profile & Security");
            forward(req, resp, "customer/profile.jsp");
        }
    }

    private Customer getSessionCustomer(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute(AuthFilter.SESSION_CUSTOMER_KEY) instanceof Customer c) {
            return c;
        }
        return null;
    }
}
