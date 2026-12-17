package com.nexora.crm.dao;

import com.nexora.crm.model.Customer;
import com.nexora.crm.model.CustomerFilter;
import com.nexora.crm.model.GrowthPoint;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface CustomerDAO {

    List<Customer> findAll(CustomerFilter filter);

    List<Customer> findPaged(CustomerFilter filter, int offset, int limit);

    int countFiltered(CustomerFilter filter);

    List<Customer> findRecent(int limit);

    Optional<Customer> findById(int id);

    Optional<Customer> findByEmail(String email);

    boolean existsByEmail(String email, Integer excludeCustomerId);

    boolean existsByMobile(String mobile, Integer excludeCustomerId);

    int countAll();

    int countByStatus(String status);

    int countPortalEnabled();

    int countCreatedWithinDays(int days);

    int countCreatedBetweenDays(int olderDaysAgo, int newerDaysAgo);

    Map<String, Integer> countBySegment();

    List<GrowthPoint> getDailyGrowth(int days);

    int getNextCodeSequence();

    Customer insert(Customer customer);

    boolean update(Customer customer);

    boolean updateStatus(int id, String status);

    int bulkUpdateStatus(List<Integer> ids, String status);

    boolean updatePasswordHash(int id, String passwordHash);

    void updateLastLogin(int id);

    boolean delete(int id);
}
