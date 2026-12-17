package com.nexora.crm.controller;

import com.nexora.crm.model.AutomationRun;
import com.nexora.crm.model.Customer;
import com.nexora.crm.model.DashboardStats;
import com.nexora.crm.service.AutomationService;
import com.nexora.crm.service.AutomationServiceImpl;
import com.nexora.crm.service.CustomerService;
import com.nexora.crm.service.CustomerServiceImpl;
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
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@WebServlet(name = "DashboardServlet", urlPatterns = {"/dashboard", "/dashboard/widgets"})
public class DashboardServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;
    public static final String SESSION_RECENTLY_VIEWED_KEY = "recentlyViewedCustomers";

    private final CustomerService customerService = new CustomerServiceImpl();
    private final SettingsService settingsService = new SettingsServiceImpl();
    private final AutomationService automationService = new AutomationServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Integer rangeParam = ValidationUtil.parsePositiveInt(req.getParameter("range"));
        int growthDays = (rangeParam != null && (rangeParam == 14 || rangeParam == 30)) ? rangeParam : 7;

        DashboardStats stats = customerService.getDashboardStats(growthDays);
        List<String> enabledWidgetsList = settingsService.getEnabledDashboardWidgets();
        Set<String> enabledWidgets = new LinkedHashSet<>(enabledWidgetsList);
        List<AutomationRun> recentRuns = automationService.getRecentRuns(4);

        req.setAttribute("stats", stats);
        req.setAttribute("growthRange", growthDays);
        req.setAttribute("enabledWidgets", enabledWidgets);
        req.setAttribute("recentlyViewed", getRecentlyViewed(req));
        req.setAttribute("recentAutomationRuns", recentRuns);
        req.setAttribute("activeNav", "dashboard");
        req.setAttribute("pageTitle", "Dashboard");
        forward(req, resp, "dashboard.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getRequestURI().substring(req.getContextPath().length());
        if ("/dashboard/widgets".equals(path)) {
            String[] selected = req.getParameterValues("widget");
            List<String> widgets = selected != null ? Arrays.asList(selected) : Collections.emptyList();
            try {
                settingsService.saveDashboardWidgets(widgets);
                setFlash(req, "success", "Dashboard workspace layout preferences saved.");
            } catch (ServiceException e) {
                setFlash(req, "error", e.getMessage());
            }
            resp.sendRedirect(req.getContextPath() + "/dashboard");
            return;
        }
        resp.sendError(HttpServletResponse.SC_NOT_FOUND);
    }

    @SuppressWarnings("unchecked")
    private List<Customer> getRecentlyViewed(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return Collections.emptyList();
        }
        Object raw = session.getAttribute(SESSION_RECENTLY_VIEWED_KEY);
        if (raw instanceof List<?> list) {
            return (List<Customer>) list;
        }
        return Collections.emptyList();
    }
}
