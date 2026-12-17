package com.nexora.crm.controller;

import com.nexora.crm.dao.DataAccessException;
import com.nexora.crm.filter.AuthFilter;
import com.nexora.crm.model.Customer;
import com.nexora.crm.service.CustomerPortalService;
import com.nexora.crm.service.CustomerPortalServiceImpl;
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

@WebServlet(name = "CustomerAuthServlet", urlPatterns = {"/customer/login", "/register", "/customer/register"})
public class CustomerAuthServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;
    private final CustomerPortalService portalService = new CustomerPortalServiceImpl();
    private final SettingsService settingsService = new SettingsServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession existing = req.getSession(false);
        if (existing != null && existing.getAttribute(AuthFilter.SESSION_CUSTOMER_KEY) instanceof Customer) {
            resp.sendRedirect(req.getContextPath() + "/customer/dashboard");
            return;
        }

        HttpSession session = req.getSession(true);
        ValidationUtil.getOrCreateCsrfToken(session);

        String path = req.getRequestURI().substring(req.getContextPath().length());
        boolean isRegister = "/register".equals(path) || "/customer/register".equals(path);

        if ("true".equals(req.getParameter("loggedOut"))) {
            req.setAttribute("infoMessage", "You have signed out of the Customer Portal.");
        } else if ("true".equals(req.getParameter("inactive"))) {
            req.setAttribute("errorMessage", "Your customer account is inactive or unavailable. Please contact an administrator.");
        } else if ("true".equals(req.getParameter("expired"))) {
            req.setAttribute("errorMessage", "Your session expired. Please submit the form again.");
        }

        boolean allowRegistration = isRegistrationAllowed();
        req.setAttribute("allowRegistration", allowRegistration);

        if (isRegister) {
            req.setAttribute("customer", new Customer());
            req.setAttribute("pageTitle", "Customer Registration");
            forward(req, resp, "customer/register.jsp");
        } else {
            req.setAttribute("pageTitle", "Customer Sign In");
            forward(req, resp, "customer/login.jsp");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getRequestURI().substring(req.getContextPath().length());
        if ("/register".equals(path) || "/customer/register".equals(path)) {
            handleRegister(req, resp);
        } else {
            handleLogin(req, resp);
        }
    }

    private void handleLogin(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = req.getParameter("email");
        String password = req.getParameter("password");

        try {
            Customer customer = portalService.login(email, password);
            HttpSession session = req.getSession(true);
            session.removeAttribute(AuthFilter.SESSION_ADMIN_KEY);
            req.changeSessionId();
            session.setAttribute(AuthFilter.SESSION_CUSTOMER_KEY, customer);
            ValidationUtil.getOrCreateCsrfToken(session);

            setFlash(req, "success", "Welcome back, " + customer.getFullName() + ".");
            resp.sendRedirect(req.getContextPath() + "/customer/dashboard");
        } catch (ServiceException e) {
            req.setAttribute("email", ValidationUtil.trimToEmpty(email));
            req.setAttribute("errorMessage", e.getMessage());
            req.setAttribute("allowRegistration", isRegistrationAllowed());
            req.setAttribute("pageTitle", "Customer Sign In");
            forward(req, resp, "customer/login.jsp");
        } catch (DataAccessException e) {
            req.setAttribute("email", ValidationUtil.trimToEmpty(email));
            req.setAttribute("errorMessage", "Database connection unavailable. Please verify MySQL is running.");
            req.setAttribute("allowRegistration", true);
            req.setAttribute("pageTitle", "Customer Sign In");
            forward(req, resp, "customer/login.jsp");
        }
    }

    private void handleRegister(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Customer customer = new Customer();
        customer.setFullName(req.getParameter("fullName"));
        customer.setEmail(req.getParameter("email"));
        customer.setMobile(req.getParameter("mobile"));
        customer.setCompany(req.getParameter("company"));
        customer.setAddress(req.getParameter("address"));

        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");

        try {
            Customer created = portalService.register(customer, password, confirmPassword);
            HttpSession session = req.getSession(true);
            session.removeAttribute(AuthFilter.SESSION_ADMIN_KEY);
            req.changeSessionId();
            session.setAttribute(AuthFilter.SESSION_CUSTOMER_KEY, created);
            ValidationUtil.getOrCreateCsrfToken(session);

            setFlash(req, "success", "Account created (" + created.getCustomerCode() + "). Welcome to NEXORA CRM.");
            resp.sendRedirect(req.getContextPath() + "/customer/dashboard");
        } catch (ServiceException e) {
            req.setAttribute("customer", customer);
            req.setAttribute("errorMessage", e.getMessage());
            req.setAttribute("fieldErrors", e.getFieldErrors());
            req.setAttribute("allowRegistration", isRegistrationAllowed());
            req.setAttribute("pageTitle", "Customer Registration");
            forward(req, resp, "customer/register.jsp");
        } catch (DataAccessException e) {
            req.setAttribute("customer", customer);
            req.setAttribute("errorMessage", "Unable to complete registration right now. Please try again later.");
            req.setAttribute("allowRegistration", true);
            req.setAttribute("pageTitle", "Customer Registration");
            forward(req, resp, "customer/register.jsp");
        }
    }

    private boolean isRegistrationAllowed() {
        try {
            return settingsService.isCustomerRegistrationAllowed();
        } catch (DataAccessException ignored) {
            return true;
        }
    }
}
