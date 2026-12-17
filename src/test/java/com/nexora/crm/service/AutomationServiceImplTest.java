package com.nexora.crm.service;

import com.nexora.crm.dao.AutomationDAO;
import com.nexora.crm.model.AutomationRule;
import com.nexora.crm.model.AutomationRun;
import com.nexora.crm.model.Customer;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class AutomationServiceImplTest {

    private CustomerServiceImplTest.InMemoryCustomerDAO customerDAO;
    private InMemoryAutomationDAO automationDAO;
    private AutomationService automationService;

    @Before
    public void setUp() {
        customerDAO = new CustomerServiceImplTest.InMemoryCustomerDAO();
        automationDAO = new InMemoryAutomationDAO();
        automationService = new AutomationServiceImpl(automationDAO, customerDAO, null);
    }

    @Test
    public void autoSegmentsEnterpriseAccountsAndExecutesPortfolioScan() throws ServiceException {
        Customer corp = new Customer();
        corp.setFullName("Kavya Nair");
        corp.setEmail("kavya@meridianglobal.com");
        corp.setMobile("+91 98201 77665");
        corp.setCompany("Meridian Global Corp");
        corp.setAddress("15 Bandra Kurla Complex, Mumbai");
        corp.setStatus(Customer.STATUS_ACTIVE);

        String recommended = automationService.resolveRecommendedSegment(corp);
        assertEquals(Customer.SEGMENT_ENTERPRISE, recommended);

        corp.setSegment(Customer.SEGMENT_STANDARD);
        corp.setCustomerCode("NX-1001");
        customerDAO.insert(corp);

        AutomationRun batchRun = automationService.executeRuleManually(1, null);
        assertEquals("SUCCESS", batchRun.getStatus());
        assertEquals(Customer.SEGMENT_ENTERPRISE, customerDAO.findById(corp.getId()).orElseThrow().getSegment());

        AutomationRun reportRun = automationService.executeRuleManually(5, null);
        assertEquals("SUCCESS", reportRun.getStatus());
        assertTrue(reportRun.getSummary().contains("Total: 1"));
    }

    @Test
    public void togglesRuleAndSkipsPausedExecution() throws ServiceException {
        assertTrue(automationService.toggleRule(4, false, null));
        assertFalse(automationDAO.findRuleById(4).orElseThrow().isEnabled());

        AutomationRun skipped = automationService.executeRuleManually(4, null);
        assertEquals("SKIPPED", skipped.getStatus());

        assertTrue(automationService.toggleRule(4, true, null));
        Customer inactive = new Customer();
        inactive.setCustomerCode("NX-1002");
        inactive.setFullName("Vikram Rao");
        inactive.setEmail("vikram@example.com");
        inactive.setMobile("+91 98111 44556");
        inactive.setAddress("22 MG Road, Bengaluru");
        inactive.setStatus(Customer.STATUS_INACTIVE);
        customerDAO.insert(inactive);

        AutomationRun scan = automationService.executeRuleManually(4, null);
        assertEquals("SUCCESS", scan.getStatus());
        assertTrue(scan.getSummary().contains("1 INACTIVE account(s)"));
        assertTrue(scan.getSummary().contains("NX-1002"));

        int scheduledCount = com.nexora.crm.util.AutomationSchedulerListener.executeScheduledRulesSafely(automationService);
        assertEquals(2, scheduledCount);
    }

    static class InMemoryAutomationDAO implements AutomationDAO {
        final Map<Integer, AutomationRule> rules = new LinkedHashMap<>();
        final List<AutomationRun> runs = new ArrayList<>();

        InMemoryAutomationDAO() {
            add(1, "AUTO_SEGMENT_BUSINESS", "Auto-Segment Business Accounts", "CUSTOMER_CREATED", "AUTO_SEGMENT");
            add(2, "WELCOME_REGISTRATION_AUDIT", "Customer Registration Notification", "CUSTOMER_REGISTERED", "LOG_NOTIFICATION");
            add(3, "STATUS_TRANSITION_GUARD", "Status Transition Compliance Log", "STATUS_CHANGED", "LOG_NOTIFICATION");
            add(4, "INACTIVE_ACCOUNT_SCAN", "Inactive Account Identification", "MANUAL_SCHEDULED", "FLAG_INACTIVE");
            add(5, "PORTFOLIO_SUMMARY_REPORT", "Scheduled Portfolio Health Report", "MANUAL_SCHEDULED", "PORTFOLIO_REPORT");
        }

        private void add(int id, String key, String name, String trigger, String action) {
            AutomationRule r = new AutomationRule();
            r.setId(id);
            r.setRuleKey(key);
            r.setName(name);
            r.setTriggerType(trigger);
            r.setActionType(action);
            r.setConditionExpr("true");
            r.setEnabled(true);
            rules.put(id, r);
        }

        @Override
        public List<AutomationRule> findAllRules() {
            return new ArrayList<>(rules.values());
        }

        @Override
        public List<AutomationRule> findEnabledRulesByTrigger(String triggerType) {
            return rules.values().stream()
                    .filter(r -> r.isEnabled() && triggerType.equals(r.getTriggerType()))
                    .toList();
        }

        @Override
        public Optional<AutomationRule> findRuleById(int id) {
            return Optional.ofNullable(rules.get(id));
        }

        @Override
        public Optional<AutomationRule> findRuleByKey(String ruleKey) {
            return rules.values().stream().filter(r -> ruleKey.equals(r.getRuleKey())).findFirst();
        }

        @Override
        public boolean updateRuleEnabled(int id, boolean enabled) {
            AutomationRule r = rules.get(id);
            if (r == null) {
                return false;
            }
            r.setEnabled(enabled);
            return true;
        }

        @Override
        public void updateRuleLastRun(int id, String status) {
            AutomationRule r = rules.get(id);
            if (r != null) {
                r.setLastStatus(status);
            }
        }

        @Override
        public void recordRun(AutomationRun run) {
            run.setId(runs.size() + 1);
            runs.add(0, run);
        }

        @Override
        public List<AutomationRun> findRecentRuns(int limit) {
            return runs.subList(0, Math.min(limit, runs.size()));
        }
    }
}
