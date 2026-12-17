package com.nexora.crm.controller;

import com.nexora.crm.filter.AuthFilter;
import com.nexora.crm.model.AdminUser;
import com.nexora.crm.model.AutomationRule;
import com.nexora.crm.model.AutomationRun;
import com.nexora.crm.service.AutomationService;
import com.nexora.crm.service.AutomationServiceImpl;
import com.nexora.crm.service.ServiceException;
import com.nexora.crm.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "AutomationServlet", urlPatterns = {"/automations"})
public class AutomationServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;
    private final AutomationService automationService = new AutomationServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<AutomationRule> rules = automationService.getAllRules();
        List<AutomationRun> runs = automationService.getRecentRuns(20);
        long enabledCount = rules.stream().filter(AutomationRule::isEnabled).count();

        req.setAttribute("rules", rules);
        req.setAttribute("runs", runs);
        req.setAttribute("enabledCount", enabledCount);
        req.setAttribute("activeNav", "automations");
        req.setAttribute("pageTitle", "Intelligent Automations");
        forward(req, resp, "automations.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Integer ruleId = ValidationUtil.parsePositiveInt(req.getParameter("ruleId"));
        String action = ValidationUtil.trimToEmpty(req.getParameter("action"));
        AdminUser actor = getSessionAdmin(req);

        if (ruleId == null) {
            setFlash(req, "error", "Invalid automation rule identifier.");
            resp.sendRedirect(req.getContextPath() + "/automations");
            return;
        }

        try {
            if ("toggle".equalsIgnoreCase(action)) {
                boolean enabled = "true".equalsIgnoreCase(req.getParameter("enabled"));
                automationService.toggleRule(ruleId, enabled, actor);
                setFlash(req, "success", "Automation rule " + (enabled ? "enabled" : "paused") + ".");
            } else if ("run".equalsIgnoreCase(action)) {
                AutomationRun result = automationService.executeRuleManually(ruleId, actor);
                String flashType = "SKIPPED".equals(result.getStatus()) ? "error" : "success";
                setFlash(req, flashType, result.getRuleName() + ": " + result.getSummary());
            } else {
                setFlash(req, "error", "Unknown automation action.");
            }
        } catch (ServiceException e) {
            setFlash(req, "error", e.getMessage());
        }

        resp.sendRedirect(req.getContextPath() + "/automations");
    }

    private AdminUser getSessionAdmin(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute(AuthFilter.SESSION_ADMIN_KEY) instanceof AdminUser admin) {
            return admin;
        }
        return null;
    }
}
