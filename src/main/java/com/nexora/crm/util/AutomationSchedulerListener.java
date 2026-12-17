package com.nexora.crm.util;

import com.nexora.crm.model.AutomationRule;
import com.nexora.crm.service.AutomationService;
import com.nexora.crm.service.AutomationServiceImpl;
import com.nexora.crm.service.ServiceException;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Manages recurring execution of scheduled CRM automation rules with single-flight concurrency protection.
 */
@WebListener
public class AutomationSchedulerListener implements ServletContextListener {

    private static final AtomicBoolean RUNNING_LOCK = new AtomicBoolean(false);
    private ScheduledExecutorService scheduler;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "nexora-automation-scheduler");
            t.setDaemon(true);
            return t;
        });
        // Run recurring scheduled automations once every 24h after startup without polluting fresh DB startup state
        scheduler.scheduleAtFixedRate(
                () -> executeScheduledRulesSafely(new AutomationServiceImpl()),
                24L,
                24L,
                TimeUnit.HOURS
        );
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        if (scheduler != null) {
            scheduler.shutdownNow();
        }
    }

    /**
     * Executes all enabled {@code MANUAL_SCHEDULED} automation rules unless an execution is already in progress.
     *
     * @return number of scheduled rules executed, or {@code 0} if skipped due to an active lock
     */
    public static int executeScheduledRulesSafely(AutomationService service) {
        if (service == null || !RUNNING_LOCK.compareAndSet(false, true)) {
            return 0;
        }
        int executed = 0;
        try {
            List<AutomationRule> rules = service.getAllRules();
            for (AutomationRule rule : rules) {
                if (rule.isEnabled() && rule.isManualRunnable()) {
                    try {
                        service.executeRuleManually(rule.getId(), null);
                        executed++;
                    } catch (ServiceException | RuntimeException ex) {
                        System.err.println("[NEXORA CRM] Scheduled automation rule failed ("
                                + rule.getRuleKey() + "): " + ex.getMessage());
                    }
                }
            }
            return executed;
        } finally {
            RUNNING_LOCK.set(false);
        }
    }
}
