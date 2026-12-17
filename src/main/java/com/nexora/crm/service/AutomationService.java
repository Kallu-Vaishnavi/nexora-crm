package com.nexora.crm.service;

import com.nexora.crm.model.AdminUser;
import com.nexora.crm.model.AutomationRule;
import com.nexora.crm.model.AutomationRun;
import com.nexora.crm.model.Customer;

import java.util.List;

public interface AutomationService {

    List<AutomationRule> getAllRules();

    List<AutomationRun> getRecentRuns(int limit);

    boolean toggleRule(int ruleId, boolean enabled, AdminUser actor) throws ServiceException;

    AutomationRun executeRuleManually(int ruleId, AdminUser actor) throws ServiceException;

    String resolveRecommendedSegment(Customer customer);

    void onCustomerCreated(Customer customer, AdminUser actor);

    void onCustomerRegistered(Customer customer);

    void onCustomerStatusChanged(Customer customer, String nextStatus, AdminUser actor);

    void onCsvImported(int importedCount, int errorCount, AdminUser actor);
}
