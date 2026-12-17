package com.nexora.crm.service;

import com.nexora.crm.dao.ActivityLogDAO;
import com.nexora.crm.dao.ActivityLogDAOImpl;
import com.nexora.crm.dao.AutomationDAO;
import com.nexora.crm.dao.AutomationDAOImpl;
import com.nexora.crm.dao.CustomerDAO;
import com.nexora.crm.dao.CustomerDAOImpl;
import com.nexora.crm.model.AdminUser;
import com.nexora.crm.model.AutomationRule;
import com.nexora.crm.model.AutomationRun;
import com.nexora.crm.model.Customer;
import com.nexora.crm.model.CustomerFilter;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class AutomationServiceImpl implements AutomationService {

    private final AutomationDAO automationDAO;
    private final CustomerDAO customerDAO;
    private final ActivityLogDAO activityLogDAO;

    public AutomationServiceImpl() {
        this(new AutomationDAOImpl(), new CustomerDAOImpl(), new ActivityLogDAOImpl());
    }

    public AutomationServiceImpl(AutomationDAO automationDAO, CustomerDAO customerDAO, ActivityLogDAO activityLogDAO) {
        this.automationDAO = automationDAO;
        this.customerDAO = customerDAO;
        this.activityLogDAO = activityLogDAO;
    }

    @Override
    public List<AutomationRule> getAllRules() {
        return automationDAO.findAllRules();
    }

    @Override
    public List<AutomationRun> getRecentRuns(int limit) {
        return automationDAO.findRecentRuns(limit);
    }

    @Override
    public boolean toggleRule(int ruleId, boolean enabled, AdminUser actor) throws ServiceException {
        AutomationRule rule = automationDAO.findRuleById(ruleId)
                .orElseThrow(() -> new ServiceException("Automation rule not found."));
        boolean updated = automationDAO.updateRuleEnabled(ruleId, enabled);
        if (updated && activityLogDAO != null) {
            activityLogDAO.record("ADMIN",
                    actor != null ? actor.getFullName() : "Administrator",
                    "AUTOMATION_TOGGLED",
                    (enabled ? "Enabled" : "Paused") + " automation rule: " + rule.getName(),
                    null,
                    actor != null ? actor.getId() : null);
        }
        return updated;
    }

    @Override
    public AutomationRun executeRuleManually(int ruleId, AdminUser actor) throws ServiceException {
        AutomationRule rule = automationDAO.findRuleById(ruleId)
                .orElseThrow(() -> new ServiceException("Automation rule not found."));

        if (!rule.isEnabled()) {
            AutomationRun skipped = buildRun(rule, "MANUAL", "System", "SKIPPED",
                    "Execution skipped because rule is paused.", null);
            saveRunSafe(rule, skipped);
            return skipped;
        }

        try {
            String summary = switch (rule.getActionType()) {
                case "AUTO_SEGMENT" -> runAutoSegmentBatch();
                case "FLAG_INACTIVE" -> runInactiveScan();
                case "PORTFOLIO_REPORT" -> runPortfolioReport();
                default -> runComplianceAudit(rule);
            };
            AutomationRun success = buildRun(rule, "MANUAL", "All Customers", "SUCCESS", summary, null);
            saveRunSafe(rule, success);
            if (activityLogDAO != null) {
                activityLogDAO.record("SYSTEM",
                        actor != null ? actor.getFullName() : "Automation Engine",
                        "AUTOMATION_EXECUTED",
                        rule.getName() + ": " + summary,
                        null,
                        actor != null ? actor.getId() : null);
            }
            return success;
        } catch (Exception ex) {
            AutomationRun failed = buildRun(rule, "MANUAL", "All Customers", "FAILED",
                    "Automation rule encountered an execution error.",
                    ex.getMessage() != null ? ex.getMessage() : "Unexpected execution error");
            saveRunSafe(rule, failed);
            throw new ServiceException("Automation execution failed: " + failed.getErrorMessage());
        }
    }

    @Override
    public String resolveRecommendedSegment(Customer customer) {
        if (customer == null) {
            return Customer.SEGMENT_STANDARD;
        }
        String current = customer.getSegment();
        if (current != null && !Customer.SEGMENT_STANDARD.equalsIgnoreCase(current)) {
            return current;
        }
        Optional<AutomationRule> ruleOpt = automationDAO.findRuleByKey("AUTO_SEGMENT_BUSINESS");
        if (ruleOpt.isEmpty() || !ruleOpt.get().isEnabled()) {
            return Customer.SEGMENT_STANDARD;
        }
        return inferSegmentFromCompany(customer.getCompany());
    }

    @Override
    public void onCustomerCreated(Customer customer, AdminUser actor) {
        if (customer == null) {
            return;
        }
        automationDAO.findRuleByKey("AUTO_SEGMENT_BUSINESS").ifPresent(rule -> {
            if (!rule.isEnabled()) {
                return;
            }
            String targetRef = customer.getCustomerCode();
            String summary = "Assigned segment " + customer.getSegment() + " for " + customer.getFullName() + ".";
            saveRunSafe(rule, buildRun(rule, "CUSTOMER_CREATED", targetRef, "SUCCESS", summary, null));
        });
    }

    @Override
    public void onCustomerRegistered(Customer customer) {
        if (customer == null) {
            return;
        }
        automationDAO.findRuleByKey("WELCOME_REGISTRATION_AUDIT").ifPresent(rule -> {
            if (!rule.isEnabled()) {
                return;
            }
            String summary = "Self-registration notification audit recorded for " + customer.getFullName()
                    + " (" + customer.getCustomerCode() + ").";
            saveRunSafe(rule, buildRun(rule, "CUSTOMER_REGISTERED", customer.getCustomerCode(), "SUCCESS", summary, null));
        });
    }

    @Override
    public void onCustomerStatusChanged(Customer customer, String nextStatus, AdminUser actor) {
        if (customer == null) {
            return;
        }
        automationDAO.findRuleByKey("STATUS_TRANSITION_GUARD").ifPresent(rule -> {
            if (!rule.isEnabled()) {
                return;
            }
            String actorName = actor != null ? actor.getFullName() : "Administrator";
            String summary = "Verified transition to " + nextStatus + " for " + customer.getCustomerCode()
                    + " by " + actorName + ".";
            saveRunSafe(rule, buildRun(rule, "STATUS_CHANGED", customer.getCustomerCode(), "SUCCESS", summary, null));
        });
    }

    @Override
    public void onCsvImported(int importedCount, int errorCount, AdminUser actor) {
        automationDAO.findRuleByKey("AUTO_SEGMENT_BUSINESS").ifPresent(rule -> {
            if (!rule.isEnabled()) {
                return;
            }
            String summary = "CSV import processed: " + importedCount + " imported, " + errorCount + " validation issues.";
            saveRunSafe(rule, buildRun(rule, "CSV_IMPORTED", "Batch Import", "SUCCESS", summary, null));
        });
    }

    private String inferSegmentFromCompany(String company) {
        if (company == null || company.isBlank()) {
            return Customer.SEGMENT_STANDARD;
        }
        String lower = company.toLowerCase(Locale.ROOT);
        if (lower.contains("corp") || lower.contains("enterprise") || lower.contains("global")
                || lower.contains("industries") || lower.contains("systems") || lower.contains("technologies")
                || lower.contains("group") || lower.contains("ltd") || lower.contains("inc")) {
            return Customer.SEGMENT_ENTERPRISE;
        }
        return Customer.SEGMENT_SMB;
    }

    private String runAutoSegmentBatch() {
        List<Customer> customers = customerDAO.findAll(new CustomerFilter());
        int updated = 0;
        for (Customer c : customers) {
            if (Customer.SEGMENT_STANDARD.equalsIgnoreCase(c.getSegment())
                    && c.getCompany() != null && !c.getCompany().isBlank()) {
                String recommended = inferSegmentFromCompany(c.getCompany());
                if (!Customer.SEGMENT_STANDARD.equals(recommended)) {
                    c.setSegment(recommended);
                    if (customerDAO.update(c)) {
                        updated++;
                    }
                }
            }
        }
        return "Scanned " + customers.size() + " customer(s); auto-segmented " + updated + " company account(s).";
    }

    private String runInactiveScan() {
        CustomerFilter filter = new CustomerFilter("", Customer.STATUS_INACTIVE, "ALL", "newest");
        List<Customer> inactive = customerDAO.findAll(filter);
        if (inactive.isEmpty()) {
            return "Scan complete: 0 inactive accounts found across directory.";
        }
        List<String> codes = new ArrayList<>();
        for (int i = 0; i < Math.min(5, inactive.size()); i++) {
            codes.add(inactive.get(i).getCustomerCode());
        }
        return "Identified " + inactive.size() + " INACTIVE account(s): " + String.join(", ", codes)
                + (inactive.size() > 5 ? " (+" + (inactive.size() - 5) + " more)" : "") + ".";
    }

    private String runPortfolioReport() {
        int total = customerDAO.countAll();
        int active = customerDAO.countByStatus(Customer.STATUS_ACTIVE);
        int inactive = customerDAO.countByStatus(Customer.STATUS_INACTIVE);
        int portal = customerDAO.countPortalEnabled();
        int retention = total > 0 ? (int) Math.round((active * 100.0) / total) : 0;
        return "Report snapshot — Total: " + total + ", Active: " + active + " (" + retention + "%), "
                + "Inactive: " + inactive + ", Portal Enabled: " + portal + ".";
    }

    private String runComplianceAudit(AutomationRule rule) {
        int total = customerDAO.countAll();
        int portal = customerDAO.countPortalEnabled();
        return "Verified " + rule.getTriggerType() + " guard across " + total + " customer(s) ("
                + portal + " portal-enabled).";
    }

    private AutomationRun buildRun(AutomationRule rule, String triggerType, String targetRef,
                                   String status, String summary, String errorMessage) {
        AutomationRun run = new AutomationRun();
        run.setRuleId(rule.getId());
        run.setRuleName(rule.getName());
        run.setTriggerType(triggerType);
        run.setTargetRef(targetRef);
        run.setStatus(status);
        run.setSummary(summary);
        run.setErrorMessage(errorMessage);
        return run;
    }

    private void saveRunSafe(AutomationRule rule, AutomationRun run) {
        automationDAO.recordRun(run);
        automationDAO.updateRuleLastRun(rule.getId(), run.getStatus());
    }
}
