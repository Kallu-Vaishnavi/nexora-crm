package com.nexora.crm.controller;

import com.nexora.crm.filter.AuthFilter;
import com.nexora.crm.model.Customer;
import com.nexora.crm.model.CustomerFilter;
import com.nexora.crm.model.PagedResult;
import com.nexora.crm.service.CustomerService;
import com.nexora.crm.service.CustomerServiceImpl;
import com.nexora.crm.util.ValidationUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

/**
 * Lightweight role-restricted JSON endpoint backing the Global Ctrl+K Command Search.
 */
@WebServlet(name = "CommandSearchServlet", urlPatterns = {"/api/search"})
public class CommandSearchServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final CustomerService customerService = new CustomerServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json; charset=UTF-8");
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute(AuthFilter.SESSION_ADMIN_KEY) == null) {
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            resp.getWriter().write("{\"error\":\"Administrator access required\",\"items\":[]}");
            return;
        }

        String query = ValidationUtil.trimToEmpty(req.getParameter("q"));
        CustomerFilter filter = new CustomerFilter(query, "ALL", "ALL", "newest");
        PagedResult<Customer> results = customerService.getPagedCustomers(filter, 1, 7);
        List<Customer> items = results.getItems();

        StringBuilder json = new StringBuilder("{\"items\":[");
        for (int i = 0; i < items.size(); i++) {
            Customer c = items.get(i);
            if (i > 0) {
                json.append(',');
            }
            json.append('{')
                    .append("\"id\":").append(c.getId()).append(',')
                    .append("\"code\":\"").append(ValidationUtil.escapeJson(c.getCustomerCode())).append("\",")
                    .append("\"name\":\"").append(ValidationUtil.escapeJson(c.getFullName())).append("\",")
                    .append("\"email\":\"").append(ValidationUtil.escapeJson(c.getEmail())).append("\",")
                    .append("\"mobile\":\"").append(ValidationUtil.escapeJson(c.getMobile())).append("\",")
                    .append("\"company\":\"").append(ValidationUtil.escapeJson(c.getCompany() != null ? c.getCompany() : "")).append("\",")
                    .append("\"segment\":\"").append(ValidationUtil.escapeJson(c.getSegment())).append("\",")
                    .append("\"status\":\"").append(ValidationUtil.escapeJson(c.getStatus())).append("\"")
                    .append('}');
        }
        json.append("]}");

        PrintWriter writer = resp.getWriter();
        writer.write(json.toString());
        writer.flush();
    }
}
