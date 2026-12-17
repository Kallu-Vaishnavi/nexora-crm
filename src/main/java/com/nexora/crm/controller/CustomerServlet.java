package com.nexora.crm.controller;

import com.nexora.crm.filter.AuthFilter;
import com.nexora.crm.model.ActivityLog;
import com.nexora.crm.model.AdminUser;
import com.nexora.crm.model.CsvImportPreview;
import com.nexora.crm.model.Customer;
import com.nexora.crm.model.CustomerFilter;
import com.nexora.crm.model.DashboardStats;
import com.nexora.crm.model.PagedResult;
import com.nexora.crm.service.CustomerService;
import com.nexora.crm.service.CustomerServiceImpl;
import com.nexora.crm.service.ServiceException;
import com.nexora.crm.service.SettingsService;
import com.nexora.crm.service.SettingsServiceImpl;
import com.nexora.crm.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@WebServlet(name = "CustomerServlet", urlPatterns = {"/customers", "/customers/*"})
@MultipartConfig(maxFileSize = 2 * 1024 * 1024, maxRequestSize = 3 * 1024 * 1024)
public class CustomerServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;
    private final CustomerService customerService = new CustomerServiceImpl();
    private final SettingsService settingsService = new SettingsServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = resolveAction(req);
        switch (action) {
            case "" -> listCustomers(req, resp);
            case "/new" -> showCreateForm(req, resp);
            case "/edit" -> showEditForm(req, resp);
            case "/view" -> showCustomerDetail(req, resp);
            case "/import" -> showImportPage(req, resp);
            case "/export" -> exportCsv(req, resp);
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = resolveAction(req);
        switch (action) {
            case "/save" -> saveCustomer(req, resp);
            case "/status" -> updateStatus(req, resp);
            case "/bulk-status" -> bulkUpdateStatus(req, resp);
            case "/import" -> processImport(req, resp);
            case "/delete" -> deleteCustomer(req, resp);
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private String resolveAction(HttpServletRequest req) {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || "/".equals(pathInfo)) {
            return "";
        }
        return pathInfo;
    }

    private void listCustomers(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        CustomerFilter filter = new CustomerFilter(
                req.getParameter("q"),
                req.getParameter("status"),
                req.getParameter("segment"),
                req.getParameter("sort")
        );

        Integer pageParam = ValidationUtil.parsePositiveInt(req.getParameter("page"));
        int page = pageParam != null ? pageParam : 1;

        Integer sizeParam = ValidationUtil.parsePositiveInt(req.getParameter("size"));
        int pageSize = sizeParam != null ? Math.max(5, Math.min(50, sizeParam)) : settingsService.getDefaultPageSize();

        PagedResult<Customer> pagedResult = customerService.getPagedCustomers(filter, page, pageSize);
        DashboardStats counts = customerService.getDashboardStats();

        req.setAttribute("pagedResult", pagedResult);
        req.setAttribute("customers", pagedResult.getItems());
        req.setAttribute("filter", filter);
        req.setAttribute("counts", counts);
        req.setAttribute("activeNav", "customers");
        req.setAttribute("pageTitle", "Customers");
        forward(req, resp, "customers/list.jsp");
    }

    private void showCreateForm(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("customer", new Customer());
        req.setAttribute("mode", "create");
        req.setAttribute("activeNav", "add-customer");
        req.setAttribute("pageTitle", "Add Customer");
        forward(req, resp, "customers/form.jsp");
    }

    private void showEditForm(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Integer id = ValidationUtil.parsePositiveInt(req.getParameter("id"));
        if (id == null) {
            setFlash(req, "error", "Invalid customer identifier.");
            resp.sendRedirect(req.getContextPath() + "/customers");
            return;
        }

        Optional<Customer> found = customerService.getCustomerById(id);
        if (found.isEmpty()) {
            setFlash(req, "error", "Customer record was not found.");
            resp.sendRedirect(req.getContextPath() + "/customers");
            return;
        }

        req.setAttribute("customer", found.get());
        req.setAttribute("mode", "edit");
        req.setAttribute("activeNav", "customers");
        req.setAttribute("pageTitle", "Edit Customer");
        forward(req, resp, "customers/form.jsp");
    }

    private void showCustomerDetail(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Integer id = ValidationUtil.parsePositiveInt(req.getParameter("id"));
        if (id == null) {
            setFlash(req, "error", "Invalid customer identifier.");
            resp.sendRedirect(req.getContextPath() + "/customers");
            return;
        }

        Optional<Customer> found = customerService.getCustomerById(id);
        if (found.isEmpty()) {
            setFlash(req, "error", "Customer record was not found.");
            resp.sendRedirect(req.getContextPath() + "/customers");
            return;
        }

        Customer target = found.get();
        trackRecentlyViewed(req, target);
        List<ActivityLog> activities = customerService.getCustomerActivities(id, 10);
        req.setAttribute("customer", target);
        req.setAttribute("customerActivities", activities);
        req.setAttribute("activeNav", "customers");
        req.setAttribute("pageTitle", target.getFullName());
        forward(req, resp, "customers/view.jsp");
    }

    private void showImportPage(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("activeNav", "import-csv");
        req.setAttribute("pageTitle", "CSV Customer Import");
        forward(req, resp, "customers/import.jsp");
    }

    private void processImport(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String rawCsv = req.getParameter("rawCsv");
        String action = ValidationUtil.trimToEmpty(req.getParameter("importAction"));

        String contentType = req.getContentType();
        if (contentType != null && contentType.toLowerCase().startsWith("multipart/form-data")) {
            try {
                Part filePart = req.getPart("csvFile");
                if (filePart != null && filePart.getSize() > 0) {
                    try (InputStream is = filePart.getInputStream()) {
                        rawCsv = new String(is.readAllBytes(), StandardCharsets.UTF_8);
                    }
                }
            } catch (Exception ignored) {
                // Fall back to pasted textarea content
            }
        }

        try {
            if ("commit".equalsIgnoreCase(action)) {
                int imported = customerService.commitCsvImport(rawCsv, getSessionAdmin(req));
                setFlash(req, "success", "Successfully imported " + imported + " customer record(s) into NEXORA CRM.");
                resp.sendRedirect(req.getContextPath() + "/customers");
                return;
            }
            CsvImportPreview preview = customerService.previewCsvImport(rawCsv);
            req.setAttribute("preview", preview);
            req.setAttribute("rawCsv", preview.getRawCsv());
        } catch (ServiceException e) {
            req.setAttribute("errorMessage", e.getMessage());
            req.setAttribute("rawCsv", rawCsv);
        }

        req.setAttribute("activeNav", "import-csv");
        req.setAttribute("pageTitle", "CSV Customer Import");
        forward(req, resp, "customers/import.jsp");
    }

    private void saveCustomer(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Integer id = ValidationUtil.parsePositiveInt(req.getParameter("id"));
        boolean isEdit = id != null;
        AdminUser actor = getSessionAdmin(req);

        Customer customer = new Customer();
        if (isEdit) {
            customer.setId(id);
            customer.setCustomerCode(req.getParameter("customerCode"));
        }
        customer.setFullName(req.getParameter("fullName"));
        customer.setEmail(req.getParameter("email"));
        customer.setMobile(req.getParameter("mobile"));
        customer.setAddress(req.getParameter("address"));
        customer.setCompany(req.getParameter("company"));
        customer.setSegment(req.getParameter("segment"));
        customer.setStatus(req.getParameter("status"));
        customer.setNotes(req.getParameter("notes"));
        String portalPassword = req.getParameter("portalPassword");

        try {
            Customer saved = isEdit
                    ? customerService.updateCustomer(customer, portalPassword, actor)
                    : customerService.createCustomer(customer, portalPassword, actor);

            setFlash(req, "success", isEdit
                    ? "Updated customer " + saved.getFullName() + " (" + saved.getCustomerCode() + ")."
                    : "Added customer " + saved.getFullName() + " (" + saved.getCustomerCode() + ").");
            resp.sendRedirect(req.getContextPath() + "/customers/view?id=" + saved.getId());
        } catch (ServiceException e) {
            if (isEdit) {
                customerService.getCustomerById(id).ifPresent(existing ->
                        customer.setPasswordHash(existing.getPasswordHash()));
            }
            req.setAttribute("customer", customer);
            req.setAttribute("mode", isEdit ? "edit" : "create");
            req.setAttribute("errorMessage", e.getMessage());
            req.setAttribute("fieldErrors", e.getFieldErrors());
            req.setAttribute("activeNav", isEdit ? "customers" : "add-customer");
            req.setAttribute("pageTitle", isEdit ? "Edit Customer" : "Add Customer");
            forward(req, resp, "customers/form.jsp");
        }
    }

    private void updateStatus(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Integer id = ValidationUtil.parsePositiveInt(req.getParameter("id"));
        String targetStatus = req.getParameter("status");
        String returnTo = req.getParameter("returnTo");
        AdminUser actor = getSessionAdmin(req);

        if (id == null) {
            setFlash(req, "error", "Invalid customer identifier.");
            resp.sendRedirect(req.getContextPath() + "/customers");
            return;
        }

        try {
            customerService.toggleCustomerStatus(id, targetStatus, actor);
            setFlash(req, "success", "Customer status updated successfully.");
        } catch (ServiceException e) {
            setFlash(req, "error", e.getMessage());
        }

        resp.sendRedirect(resolveSafeRedirect(req, returnTo));
    }

    private void bulkUpdateStatus(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String[] rawIds = req.getParameterValues("customerIds");
        String targetStatus = req.getParameter("targetStatus");
        List<Integer> ids = new ArrayList<>();
        if (rawIds != null) {
            for (String s : rawIds) {
                Integer parsed = ValidationUtil.parsePositiveInt(s);
                if (parsed != null) {
                    ids.add(parsed);
                }
            }
        }
        try {
            int updated = customerService.bulkUpdateStatus(ids, targetStatus, getSessionAdmin(req));
            setFlash(req, "success", "Updated " + updated + " selected customer(s) to " + ValidationUtil.normalizeStatus(targetStatus) + ".");
        } catch (ServiceException e) {
            setFlash(req, "error", e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/customers");
    }

    private void deleteCustomer(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Integer id = ValidationUtil.parsePositiveInt(req.getParameter("id"));
        AdminUser actor = getSessionAdmin(req);
        if (id == null) {
            setFlash(req, "error", "Invalid customer identifier.");
            resp.sendRedirect(req.getContextPath() + "/customers");
            return;
        }

        try {
            customerService.deleteCustomer(id, actor);
            setFlash(req, "success", "Customer record deleted permanently.");
        } catch (ServiceException e) {
            setFlash(req, "error", e.getMessage());
        }

        resp.sendRedirect(req.getContextPath() + "/customers");
    }

    private void exportCsv(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        CustomerFilter filter = new CustomerFilter(
                req.getParameter("q"),
                req.getParameter("status"),
                req.getParameter("segment"),
                req.getParameter("sort")
        );
        List<Customer> customers = customerService.getCustomers(filter);

        resp.setContentType("text/csv; charset=UTF-8");
        resp.setHeader("Content-Disposition", "attachment; filename=\"nexora-customers.csv\"");

        PrintWriter writer = resp.getWriter();
        writer.println("Code,Full Name,Email,Mobile,Company,Segment,Address,Status,Portal Access,Registered At");
        for (Customer c : customers) {
            writer.printf("%s,%s,%s,%s,%s,%s,%s,%s,%s,%s%n",
                    ValidationUtil.escapeCsv(c.getCustomerCode()),
                    ValidationUtil.escapeCsv(c.getFullName()),
                    ValidationUtil.escapeCsv(c.getEmail()),
                    ValidationUtil.escapeCsv(c.getMobile()),
                    ValidationUtil.escapeCsv(c.getCompany()),
                    ValidationUtil.escapeCsv(c.getSegment()),
                    ValidationUtil.escapeCsv(c.getAddress()),
                    ValidationUtil.escapeCsv(c.getStatus()),
                    ValidationUtil.escapeCsv(c.isPortalEnabled() ? "Enabled" : "Not Set"),
                    ValidationUtil.escapeCsv(c.getFormattedCreatedAt()));
        }
        writer.flush();
    }

    @SuppressWarnings("unchecked")
    private void trackRecentlyViewed(HttpServletRequest req, Customer target) {
        HttpSession session = req.getSession(true);
        List<Customer> list = session.getAttribute(DashboardServlet.SESSION_RECENTLY_VIEWED_KEY) instanceof List<?> raw
                ? new ArrayList<>((List<Customer>) raw)
                : new ArrayList<>();
        list.removeIf(c -> c.getId() == target.getId());
        list.add(0, target);
        if (list.size() > 5) {
            list = new ArrayList<>(list.subList(0, 5));
        }
        session.setAttribute(DashboardServlet.SESSION_RECENTLY_VIEWED_KEY, list);
    }

    private AdminUser getSessionAdmin(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute(AuthFilter.SESSION_ADMIN_KEY) instanceof AdminUser admin) {
            return admin;
        }
        return null;
    }

    private String resolveSafeRedirect(HttpServletRequest req, String returnTo) {
        String context = req.getContextPath();
        if (returnTo != null && returnTo.startsWith("/") && !returnTo.startsWith("//")) {
            return context + returnTo;
        }
        return context + "/customers";
    }
}
