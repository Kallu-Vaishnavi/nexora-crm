package com.nexora.crm.service;

import com.nexora.crm.dao.AppSettingsDAO;
import com.nexora.crm.dao.AppSettingsDAOImpl;
import com.nexora.crm.util.ValidationUtil;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class SettingsServiceImpl implements SettingsService {

    private final AppSettingsDAO appSettingsDAO;

    public SettingsServiceImpl() {
        this(new AppSettingsDAOImpl());
    }

    public SettingsServiceImpl(AppSettingsDAO appSettingsDAO) {
        this.appSettingsDAO = appSettingsDAO;
    }

    private static final List<String> ALL_WIDGETS = Arrays.asList(
            "kpis", "analytics", "segments", "recent", "activity", "viewed"
    );

    @Override
    public Map<String, String> getAllSettings() {
        Map<String, String> defaults = new LinkedHashMap<>();
        defaults.put("company_name", "NEXORA CRM");
        defaults.put("support_email", "support@nexoracrm.com");
        defaults.put("allow_customer_registration", "true");
        defaults.put("default_page_size", "8");
        defaults.put("dashboard_widgets", String.join(",", ALL_WIDGETS));
        defaults.putAll(appSettingsDAO.findAll());
        return defaults;
    }

    @Override
    public List<String> getEnabledDashboardWidgets() {
        String raw = appSettingsDAO.getSetting("dashboard_widgets", String.join(",", ALL_WIDGETS));
        Set<String> enabled = new LinkedHashSet<>();
        if (raw != null && !raw.isBlank()) {
            for (String token : raw.split(",")) {
                String clean = token.trim().toLowerCase();
                if (ALL_WIDGETS.contains(clean)) {
                    enabled.add(clean);
                }
            }
        }
        return enabled.isEmpty() ? new ArrayList<>(ALL_WIDGETS) : new ArrayList<>(enabled);
    }

    @Override
    public void saveDashboardWidgets(List<String> widgets) throws ServiceException {
        Set<String> valid = new LinkedHashSet<>();
        if (widgets != null) {
            for (String w : widgets) {
                if (w != null) {
                    String clean = w.trim().toLowerCase();
                    if (ALL_WIDGETS.contains(clean)) {
                        valid.add(clean);
                    }
                }
            }
        }
        if (valid.isEmpty()) {
            valid.add("kpis");
        }
        Map<String, String> payload = new LinkedHashMap<>();
        payload.put("dashboard_widgets", String.join(",", valid));
        appSettingsDAO.saveAll(payload);
    }

    @Override
    public boolean isCustomerRegistrationAllowed() {
        return !"false".equalsIgnoreCase(appSettingsDAO.getSetting("allow_customer_registration", "true"));
    }

    @Override
    public int getDefaultPageSize() {
        Integer parsed = ValidationUtil.parsePositiveInt(appSettingsDAO.getSetting("default_page_size", "8"));
        if (parsed == null) {
            return 8;
        }
        return Math.max(5, Math.min(50, parsed));
    }

    @Override
    public void updateApplicationSettings(String companyName, String supportEmail,
                                          boolean allowRegistration, int defaultPageSize) throws ServiceException {
        String cleanCompany = ValidationUtil.trimToNull(companyName);
        String cleanEmail = ValidationUtil.trimToNull(supportEmail);

        Map<String, String> errors = new LinkedHashMap<>();
        if (cleanCompany == null || cleanCompany.length() < 2 || cleanCompany.length() > 80) {
            errors.put("companyName", "Organization name must be between 2 and 80 characters.");
        }
        if (cleanEmail == null || !ValidationUtil.isValidEmail(cleanEmail)) {
            errors.put("supportEmail", "Please enter a valid support email address.");
        }
        if (defaultPageSize < 5 || defaultPageSize > 50) {
            errors.put("defaultPageSize", "Page size must be between 5 and 50 rows.");
        }
        if (!errors.isEmpty()) {
            throw new ServiceException("Please correct the highlighted application settings.", errors);
        }

        Map<String, String> payload = new LinkedHashMap<>();
        payload.put("company_name", cleanCompany);
        payload.put("support_email", cleanEmail.toLowerCase());
        payload.put("allow_customer_registration", String.valueOf(allowRegistration));
        payload.put("default_page_size", String.valueOf(defaultPageSize));
        appSettingsDAO.saveAll(payload);
    }
}
