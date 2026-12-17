package com.nexora.crm.dao;

import com.nexora.crm.model.ActivityLog;

import java.util.List;

public interface ActivityLogDAO {

    void record(String actorType, String actorName, String action, String description, Integer customerId, Integer adminId);

    List<ActivityLog> findRecent(int limit);

    List<ActivityLog> findByCustomerId(int customerId, int limit);
}
