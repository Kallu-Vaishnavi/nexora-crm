package com.nexora.crm.service;

import com.nexora.crm.model.ActivityLog;
import com.nexora.crm.model.AdminUser;
import com.nexora.crm.model.CsvImportPreview;
import com.nexora.crm.model.Customer;
import com.nexora.crm.model.CustomerFilter;
import com.nexora.crm.model.DashboardStats;
import com.nexora.crm.model.PagedResult;

import java.util.List;
import java.util.Optional;

public interface CustomerService {

    DashboardStats getDashboardStats();

    DashboardStats getDashboardStats(int growthDays);

    List<Customer> getCustomers(CustomerFilter filter);

    PagedResult<Customer> getPagedCustomers(CustomerFilter filter, int page, int pageSize);

    Optional<Customer> getCustomerById(int id);

    List<ActivityLog> getCustomerActivities(int customerId, int limit);

    Customer createCustomer(Customer customer) throws ServiceException;

    Customer createCustomer(Customer customer, String initialPassword, AdminUser actor) throws ServiceException;

    Customer updateCustomer(Customer customer) throws ServiceException;

    Customer updateCustomer(Customer customer, String resetPassword, AdminUser actor) throws ServiceException;

    boolean toggleCustomerStatus(int id, String targetStatus) throws ServiceException;

    boolean toggleCustomerStatus(int id, String targetStatus, AdminUser actor) throws ServiceException;

    int bulkUpdateStatus(List<Integer> ids, String targetStatus, AdminUser actor) throws ServiceException;

    CsvImportPreview previewCsvImport(String rawCsv) throws ServiceException;

    int commitCsvImport(String rawCsv, AdminUser actor) throws ServiceException;

    boolean deleteCustomer(int id) throws ServiceException;

    boolean deleteCustomer(int id, AdminUser actor) throws ServiceException;
}
