package com.nexora.crm.service;

import com.nexora.crm.dao.ActivityLogDAO;
import com.nexora.crm.dao.ActivityLogDAOImpl;
import com.nexora.crm.dao.AutomationDAOImpl;
import com.nexora.crm.dao.CustomerDAO;
import com.nexora.crm.dao.CustomerDAOImpl;
import com.nexora.crm.model.ActivityLog;
import com.nexora.crm.model.AdminUser;
import com.nexora.crm.model.CsvImportPreview;
import com.nexora.crm.model.CsvImportRow;
import com.nexora.crm.model.Customer;
import com.nexora.crm.model.CustomerFilter;
import com.nexora.crm.model.DashboardStats;
import com.nexora.crm.model.PagedResult;
import com.nexora.crm.util.PasswordUtil;
import com.nexora.crm.util.ValidationUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class CustomerServiceImpl implements CustomerService {

    private final CustomerDAO customerDAO;
    private final ActivityLogDAO activityLogDAO;
    private final AutomationService automationService;

    public CustomerServiceImpl() {
        CustomerDAO cDao = new CustomerDAOImpl();
        ActivityLogDAO aDao = new ActivityLogDAOImpl();
        this.customerDAO = cDao;
        this.activityLogDAO = aDao;
        this.automationService = new AutomationServiceImpl(new AutomationDAOImpl(), cDao, aDao);
    }

    public CustomerServiceImpl(CustomerDAO customerDAO) {
        this(customerDAO, null, null);
    }

    public CustomerServiceImpl(CustomerDAO customerDAO, ActivityLogDAO activityLogDAO) {
        this(customerDAO, activityLogDAO, null);
    }

    public CustomerServiceImpl(CustomerDAO customerDAO, ActivityLogDAO activityLogDAO, AutomationService automationService) {
        this.customerDAO = customerDAO;
        this.activityLogDAO = activityLogDAO;
        this.automationService = automationService;
    }

    @Override
    public DashboardStats getDashboardStats() {
        return getDashboardStats(7);
    }

    @Override
    public DashboardStats getDashboardStats(int growthDays) {
        int safeRange = (growthDays == 14 || growthDays == 30) ? growthDays : 7;
        DashboardStats stats = new DashboardStats();
        stats.setTotalCustomers(customerDAO.countAll());
        stats.setActiveCustomers(customerDAO.countByStatus(Customer.STATUS_ACTIVE));
        stats.setInactiveCustomers(customerDAO.countByStatus(Customer.STATUS_INACTIVE));
        stats.setPortalEnabledCustomers(customerDAO.countPortalEnabled());
        stats.setAddedLast7Days(customerDAO.countCreatedWithinDays(7));
        stats.setAddedLast30Days(customerDAO.countCreatedWithinDays(30));
        stats.setAddedInSelectedRange(customerDAO.countCreatedWithinDays(safeRange));
        stats.setAddedInPreviousRange(customerDAO.countCreatedBetweenDays(safeRange * 2, safeRange));
        stats.setGrowthRangeDays(safeRange);
        stats.setSegmentCounts(customerDAO.countBySegment());
        stats.setRecentCustomers(customerDAO.findRecent(6));
        stats.setGrowthPoints(customerDAO.getDailyGrowth(safeRange));
        stats.setRecentActivities(activityLogDAO != null ? activityLogDAO.findRecent(8) : Collections.emptyList());
        return stats;
    }

    @Override
    public List<Customer> getCustomers(CustomerFilter filter) {
        return customerDAO.findAll(filter);
    }

    @Override
    public PagedResult<Customer> getPagedCustomers(CustomerFilter filter, int page, int pageSize) {
        int safeSize = Math.max(1, Math.min(50, pageSize));
        int total = customerDAO.countFiltered(filter);
        int totalPages = total == 0 ? 1 : (int) Math.ceil((double) total / safeSize);
        int safePage = Math.max(1, Math.min(page, totalPages));
        int offset = (safePage - 1) * safeSize;
        List<Customer> items = customerDAO.findPaged(filter, offset, safeSize);
        return new PagedResult<>(items, safePage, safeSize, total);
    }

    @Override
    public Optional<Customer> getCustomerById(int id) {
        if (id <= 0) {
            return Optional.empty();
        }
        return customerDAO.findById(id);
    }

    @Override
    public List<ActivityLog> getCustomerActivities(int customerId, int limit) {
        if (activityLogDAO == null || customerId <= 0) {
            return Collections.emptyList();
        }
        return activityLogDAO.findByCustomerId(customerId, limit);
    }

    @Override
    public Customer createCustomer(Customer customer) throws ServiceException {
        return createCustomer(customer, null, null);
    }

    @Override
    public Customer createCustomer(Customer customer, String initialPassword, AdminUser actor) throws ServiceException {
        sanitizeAndValidate(customer, null, initialPassword);
        if (!ValidationUtil.isBlank(initialPassword)) {
            customer.setPasswordHash(PasswordUtil.hashPassword(initialPassword));
        }
        if (automationService != null) {
            customer.setSegment(automationService.resolveRecommendedSegment(customer));
        }
        int seq = customerDAO.getNextCodeSequence();
        customer.setCustomerCode("NX-" + seq);
        Customer created = customerDAO.insert(customer);
        recordActivity("ADMIN", actor != null ? actor.getFullName() : "Administrator",
                "CUSTOMER_CREATED",
                "Created customer " + created.getCustomerCode() + " (" + created.getFullName() + ")",
                created.getId(), actor != null ? actor.getId() : null);
        if (automationService != null) {
            automationService.onCustomerCreated(created, actor);
        }
        return created;
    }

    @Override
    public Customer updateCustomer(Customer customer) throws ServiceException {
        return updateCustomer(customer, null, null);
    }

    @Override
    public Customer updateCustomer(Customer customer, String resetPassword, AdminUser actor) throws ServiceException {
        if (customer == null || customer.getId() <= 0) {
            throw new ServiceException("Invalid customer record specified.");
        }
        Customer existing = customerDAO.findById(customer.getId())
                .orElseThrow(() -> new ServiceException("Customer record not found."));

        sanitizeAndValidate(customer, existing.getId(), resetPassword);
        customer.setCustomerCode(existing.getCustomerCode());
        if (!customerDAO.update(customer)) {
            throw new ServiceException("Unable to update customer record.");
        }
        if (!ValidationUtil.isBlank(resetPassword)) {
            customerDAO.updatePasswordHash(customer.getId(), PasswordUtil.hashPassword(resetPassword));
        }
        Customer updated = customerDAO.findById(customer.getId()).orElse(customer);
        recordActivity("ADMIN", actor != null ? actor.getFullName() : "Administrator",
                "PROFILE_UPDATED",
                "Updated customer profile " + updated.getCustomerCode() + " (" + updated.getFullName() + ")",
                updated.getId(), actor != null ? actor.getId() : null);
        return updated;
    }

    @Override
    public boolean toggleCustomerStatus(int id, String targetStatus) throws ServiceException {
        return toggleCustomerStatus(id, targetStatus, null);
    }

    @Override
    public boolean toggleCustomerStatus(int id, String targetStatus, AdminUser actor) throws ServiceException {
        if (id <= 0) {
            throw new ServiceException("Invalid customer ID.");
        }
        Customer existing = customerDAO.findById(id)
                .orElseThrow(() -> new ServiceException("Customer record not found."));

        String nextStatus = ValidationUtil.isBlank(targetStatus)
                ? (existing.isActiveStatus() ? Customer.STATUS_INACTIVE : Customer.STATUS_ACTIVE)
                : ValidationUtil.normalizeStatus(targetStatus);
        boolean ok = customerDAO.updateStatus(id, nextStatus);
        if (ok) {
            recordActivity("ADMIN", actor != null ? actor.getFullName() : "Administrator",
                    "STATUS_CHANGED",
                    "Changed " + existing.getCustomerCode() + " (" + existing.getFullName() + ") status to " + nextStatus,
                    existing.getId(), actor != null ? actor.getId() : null);
            if (automationService != null) {
                automationService.onCustomerStatusChanged(existing, nextStatus, actor);
            }
        }
        return ok;
    }

    @Override
    public int bulkUpdateStatus(List<Integer> ids, String targetStatus, AdminUser actor) throws ServiceException {
        if (ids == null || ids.isEmpty()) {
            throw new ServiceException("Select at least one customer to update.");
        }
        String normalizedStatus = ValidationUtil.normalizeStatus(targetStatus);
        int updated = customerDAO.bulkUpdateStatus(ids, normalizedStatus);
        if (updated > 0) {
            recordActivity("ADMIN", actor != null ? actor.getFullName() : "Administrator",
                    "BULK_STATUS_CHANGED",
                    "Bulk updated " + updated + " customer account(s) to " + normalizedStatus,
                    null, actor != null ? actor.getId() : null);
            if (automationService != null) {
                Customer summaryTarget = new Customer();
                summaryTarget.setCustomerCode("BULK-" + updated);
                automationService.onCustomerStatusChanged(summaryTarget, normalizedStatus, actor);
            }
        }
        return updated;
    }

    @Override
    public CsvImportPreview previewCsvImport(String rawCsv) throws ServiceException {
        if (ValidationUtil.isBlank(rawCsv)) {
            throw new ServiceException("Please provide CSV rows or upload a CSV file to preview.");
        }
        String[] lines = rawCsv.replace("\r\n", "\n").replace("\r", "\n").split("\n");
        List<CsvImportRow> parsedRows = new ArrayList<>();
        Set<String> seenEmails = new HashSet<>();
        Set<String> seenMobiles = new HashSet<>();
        int rowIndex = 0;

        for (String rawLine : lines) {
            if (rawLine == null || rawLine.trim().isEmpty()) {
                continue;
            }
            List<String> cols = ValidationUtil.parseCsvLine(rawLine);
            if (rowIndex == 0 && !cols.isEmpty() && isHeaderRow(cols)) {
                rowIndex++;
                continue;
            }
            rowIndex++;
            CsvImportRow importRow = new CsvImportRow();
            importRow.setRowNumber(rowIndex);

            Customer c = new Customer();
            String fullName = cols.size() > 0 ? cols.get(0) : "";
            String email = cols.size() > 1 ? cols.get(1) : "";
            String mobile = cols.size() > 2 ? cols.get(2) : "";
            String company = cols.size() > 3 ? cols.get(3) : "";
            String address = cols.size() > 4 ? cols.get(4) : "";
            String segment = cols.size() > 5 ? cols.get(5) : Customer.SEGMENT_STANDARD;
            String status = cols.size() > 6 ? cols.get(6) : Customer.STATUS_ACTIVE;
            String notes = cols.size() > 7 ? cols.get(7) : "";

            c.setFullName(ValidationUtil.trimToEmpty(fullName));
            c.setEmail(ValidationUtil.trimToEmpty(email).toLowerCase());
            c.setMobile(ValidationUtil.trimToEmpty(mobile));
            c.setCompany(ValidationUtil.trimToNull(company));
            c.setAddress(ValidationUtil.trimToEmpty(address));
            c.setSegment(ValidationUtil.normalizeSegment(segment));
            c.setStatus(ValidationUtil.normalizeStatus(status));
            c.setNotes(ValidationUtil.trimToNull(notes));
            importRow.setCustomer(c);

            List<String> rowErrors = validateImportRow(c, seenEmails, seenMobiles);
            if (rowErrors.isEmpty()) {
                seenEmails.add(c.getEmail().toLowerCase());
                seenMobiles.add(c.getMobile().replaceAll("[^0-9]", ""));
                importRow.setValid(true);
            } else {
                importRow.setValid(false);
                importRow.setErrorMessage(String.join("; ", rowErrors));
            }
            parsedRows.add(importRow);
        }

        if (parsedRows.isEmpty()) {
            throw new ServiceException("No data rows were found in the submitted CSV.");
        }

        CsvImportPreview preview = new CsvImportPreview();
        preview.setRawCsv(rawCsv);
        preview.setRows(parsedRows);
        return preview;
    }

    @Override
    public int commitCsvImport(String rawCsv, AdminUser actor) throws ServiceException {
        CsvImportPreview preview = previewCsvImport(rawCsv);
        if (preview.getValidCount() == 0) {
            throw new ServiceException("No valid rows are available to import. Resolve validation errors first.");
        }
        int imported = 0;
        int seq = customerDAO.getNextCodeSequence();
        for (CsvImportRow row : preview.getRows()) {
            if (!row.isValid()) {
                continue;
            }
            Customer candidate = row.getCustomer();
            if (automationService != null) {
                candidate.setSegment(automationService.resolveRecommendedSegment(candidate));
            }
            candidate.setCustomerCode("NX-" + seq++);
            customerDAO.insert(candidate);
            imported++;
        }
        recordActivity("ADMIN", actor != null ? actor.getFullName() : "Administrator",
                "CSV_IMPORTED",
                "Imported " + imported + " customer record(s) via CSV (" + preview.getErrorCount() + " skipped)",
                null, actor != null ? actor.getId() : null);
        if (automationService != null) {
            automationService.onCsvImported(imported, preview.getErrorCount(), actor);
        }
        return imported;
    }

    private boolean isHeaderRow(List<String> cols) {
        String c0 = cols.get(0).toLowerCase();
        String c1 = cols.size() > 1 ? cols.get(1).toLowerCase() : "";
        return (c0.contains("name") || c0.contains("customer")) && (c1.contains("email") || c1.contains("mail"));
    }

    private List<String> validateImportRow(Customer c, Set<String> seenEmails, Set<String> seenMobiles) {
        List<String> rowErrors = new ArrayList<>();
        if (ValidationUtil.isBlank(c.getFullName()) || c.getFullName().length() < 2) {
            rowErrors.add("Invalid full name");
        }
        if (ValidationUtil.isBlank(c.getEmail()) || !ValidationUtil.isValidEmail(c.getEmail())) {
            rowErrors.add("Invalid email");
        } else if (seenEmails.contains(c.getEmail().toLowerCase())) {
            rowErrors.add("Duplicate email in CSV");
        } else if (customerDAO.existsByEmail(c.getEmail(), null)) {
            rowErrors.add("Email already exists in CRM");
        }

        String mobileDigits = c.getMobile() == null ? "" : c.getMobile().replaceAll("[^0-9]", "");
        if (ValidationUtil.isBlank(c.getMobile()) || !ValidationUtil.isValidMobile(c.getMobile())) {
            rowErrors.add("Invalid mobile (7-15 digits)");
        } else if (seenMobiles.contains(mobileDigits)) {
            rowErrors.add("Duplicate mobile in CSV");
        } else if (customerDAO.existsByMobile(c.getMobile(), null)) {
            rowErrors.add("Mobile already exists in CRM");
        }

        if (ValidationUtil.isBlank(c.getAddress()) || c.getAddress().length() < 5) {
            rowErrors.add("Address too short (min 5 chars)");
        }
        return rowErrors;
    }

    @Override
    public boolean deleteCustomer(int id) throws ServiceException {
        return deleteCustomer(id, null);
    }

    @Override
    public boolean deleteCustomer(int id, AdminUser actor) throws ServiceException {
        if (id <= 0) {
            throw new ServiceException("Invalid customer ID.");
        }
        Customer existing = customerDAO.findById(id)
                .orElseThrow(() -> new ServiceException("Customer record no longer exists."));
        boolean deleted = customerDAO.delete(id);
        if (deleted) {
            recordActivity("ADMIN", actor != null ? actor.getFullName() : "Administrator",
                    "CUSTOMER_DELETED",
                    "Deleted customer " + existing.getCustomerCode() + " (" + existing.getFullName() + ")",
                    null, actor != null ? actor.getId() : null);
        }
        return deleted;
    }

    private void sanitizeAndValidate(Customer customer, Integer existingId, String optionalPassword) throws ServiceException {
        if (customer == null) {
            throw new ServiceException("Customer details are required.");
        }

        Map<String, String> errors = new LinkedHashMap<>();

        String fullName = ValidationUtil.trimToNull(customer.getFullName());
        String email = ValidationUtil.trimToNull(customer.getEmail());
        String mobile = ValidationUtil.trimToNull(customer.getMobile());
        String address = ValidationUtil.trimToNull(customer.getAddress());
        String company = ValidationUtil.trimToNull(customer.getCompany());
        String segment = ValidationUtil.normalizeSegment(customer.getSegment());
        String notes = ValidationUtil.trimToNull(customer.getNotes());
        String status = ValidationUtil.normalizeStatus(customer.getStatus());

        if (fullName == null || fullName.length() < 2) {
            errors.put("fullName", "Full name must be at least 2 characters.");
        } else if (fullName.length() > 120) {
            errors.put("fullName", "Full name cannot exceed 120 characters.");
        }

        if (email == null || !ValidationUtil.isValidEmail(email)) {
            errors.put("email", "Please enter a valid email address.");
        } else if (customerDAO.existsByEmail(email, existingId)) {
            errors.put("email", "A customer with this email address already exists.");
        }

        if (mobile == null || !ValidationUtil.isValidMobile(mobile)) {
            errors.put("mobile", "Please enter a valid mobile number (7-15 digits).");
        } else if (customerDAO.existsByMobile(mobile, existingId)) {
            errors.put("mobile", "A customer with this mobile number already exists.");
        }

        if (address == null || address.length() < 5) {
            errors.put("address", "Address must be at least 5 characters.");
        } else if (address.length() > 500) {
            errors.put("address", "Address cannot exceed 500 characters.");
        }

        if (company != null && company.length() > 120) {
            errors.put("company", "Company name cannot exceed 120 characters.");
        }

        if (notes != null && notes.length() > 500) {
            errors.put("notes", "Notes cannot exceed 500 characters.");
        }

        if (!ValidationUtil.isBlank(optionalPassword) && optionalPassword.length() < 8) {
            errors.put("portalPassword", "Portal password must be at least 8 characters if provided.");
        }

        if (!errors.isEmpty()) {
            throw new ServiceException("Please fix the highlighted fields.", errors);
        }

        customer.setFullName(fullName);
        customer.setEmail(email.toLowerCase());
        customer.setMobile(mobile);
        customer.setAddress(address);
        customer.setCompany(company);
        customer.setSegment(segment);
        customer.setNotes(notes);
        customer.setStatus(status);
    }

    private void recordActivity(String actorType, String actorName, String action, String description,
                                Integer customerId, Integer adminId) {
        if (activityLogDAO != null) {
            activityLogDAO.record(actorType, actorName, action, description, customerId, adminId);
        }
    }
}
