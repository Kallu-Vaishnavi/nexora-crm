package com.nexora.crm.service;

import java.util.List;
import java.util.Map;

public interface SettingsService {

    Map<String, String> getAllSettings();

    boolean isCustomerRegistrationAllowed();

    int getDefaultPageSize();

    List<String> getEnabledDashboardWidgets();

    void saveDashboardWidgets(List<String> widgets) throws ServiceException;

    void updateApplicationSettings(String companyName, String supportEmail, boolean allowRegistration, int defaultPageSize)
            throws ServiceException;
}
