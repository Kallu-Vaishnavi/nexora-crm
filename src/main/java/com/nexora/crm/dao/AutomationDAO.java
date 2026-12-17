package com.nexora.crm.dao;

import com.nexora.crm.model.AutomationRule;
import com.nexora.crm.model.AutomationRun;

import java.util.List;
import java.util.Optional;

public interface AutomationDAO {

    List<AutomationRule> findAllRules();

    List<AutomationRule> findEnabledRulesByTrigger(String triggerType);

    Optional<AutomationRule> findRuleById(int id);

    Optional<AutomationRule> findRuleByKey(String ruleKey);

    boolean updateRuleEnabled(int id, boolean enabled);

    void updateRuleLastRun(int id, String status);

    void recordRun(AutomationRun run);

    List<AutomationRun> findRecentRuns(int limit);
}
