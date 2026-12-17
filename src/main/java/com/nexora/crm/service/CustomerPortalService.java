package com.nexora.crm.service;

import com.nexora.crm.model.ActivityLog;
import com.nexora.crm.model.Customer;

import java.util.List;

public interface CustomerPortalService {

    Customer register(Customer customer, String rawPassword, String confirmPassword) throws ServiceException;

    Customer login(String email, String password) throws ServiceException;

    Customer updateOwnProfile(int customerId, String fullName, String email, String mobile,
                              String company, String address) throws ServiceException;

    void changeOwnPassword(int customerId, String currentPassword, String newPassword, String confirmPassword)
            throws ServiceException;

    List<ActivityLog> getOwnActivities(int customerId, int limit);
}
