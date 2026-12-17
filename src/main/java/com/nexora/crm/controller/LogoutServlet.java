package com.nexora.crm.controller;

import com.nexora.crm.filter.AuthFilter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet(name = "LogoutServlet", urlPatterns = {"/logout", "/customer/logout"})
public class LogoutServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        performLogout(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        performLogout(req, resp);
    }

    private void performLogout(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = req.getRequestURI().substring(req.getContextPath().length());
        HttpSession session = req.getSession(false);
        boolean wasCustomer = path.startsWith("/customer")
                || (session != null && session.getAttribute(AuthFilter.SESSION_CUSTOMER_KEY) != null
                    && session.getAttribute(AuthFilter.SESSION_ADMIN_KEY) == null);

        if (session != null) {
            session.invalidate();
        }
        String target = wasCustomer ? "/customer/login?loggedOut=true" : "/login?loggedOut=true";
        resp.sendRedirect(req.getContextPath() + target);
    }
}
