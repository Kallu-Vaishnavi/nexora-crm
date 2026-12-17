package com.nexora.crm.dao;

import java.util.Map;

public interface AppSettingsDAO {

    Map<String, String> findAll();

    String getSetting(String key, String defaultValue);

    void saveAll(Map<String, String> settings);
}
