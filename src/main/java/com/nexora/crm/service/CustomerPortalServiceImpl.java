package com.nexora.crm.service;

import com.nexora.crm.dao.ActivityLogDAO;
import com.nexora.crm.dao.ActivityLogDAOImpl;
import com.nexora.crm.dao.AppSettingsDAO;
import com.nexora.crm.dao.AppSettingsDAOImpl;
import com.nexora.crm.dao.AutomationDAOImpl;
import com.nexora.crm.dao.CustomerDAO;
import com.nexora.crm.dao.CustomerDAOImpl;
import com.nexora.crm.model.ActivityLog;
import com.nexora.crm.model.Customer;
import com.nexora.crm.util.PasswordUtil;
import com.nexora.crm.util.ValidationUtil;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CustomerPortalServiceImpl implements CustomerPortalService {

    private final CustomerDAO customerDAO;
    private final ActivityLogDAO activityLogDAO;
    private final AppSettingsDAO appSettingsDAO;
    private final AutomationService automationService;

    public CustomerPortalServiceImpl() {
        CustomerDAO cDao = new CustomerDAOImpl();
        ActivityLogDAO aDao = new ActivityLogDAOImpl();
        this.customerDAO = cDao;
        this.activityLogDAO = aDao;
        this.appSettingsDAO = new AppSettingsDAOImpl();
        this.automationService = new AutomationServiceImpl(new AutomationDAOImpl(), cDao, aDao);
    }

    public CustomerPortalServiceImpl(CustomerDAO customerDAO, ActivityLogDAO activityLogDAO, AppSettingsDAO appSettingsDAO) {
        this.customerDAO = customerDAO;
        this.activityLogDAO = activityLogDAO;
        this.appSettingsDAO = appSettingsDAO;
        this.automationService = null;
    }

    @Override
    public Customer register(Customer customer, String rawPassword, String confirmPassword) throws ServiceException {
        if (appSettingsDAO != null
                && "false".equalsIgnoreCase(appSettingsDAO.getSetting("allow_customer_registration", "true"))) {
            throw new ServiceException("Self-registration is currently disabled by the administrator.");
        }
        if (customer == null) {
            throw new ServiceException("Registration details are required.");
        }

        Map<String, String> errors = validateCustomerFields(
                customer.getFullName(), customer.getEmail(), customer.getMobile(),
                customer.getCompany(), customer.getAddress(), null);

        if (ValidationUtil.isBlank(rawPassword) || rawPassword.length() < 8) {
            errors.put("password", "Password must be at least 8 characters long.");
        } else if (!rawPassword.equals(confirmPassword)) {
            errors.put("confirmPassword", "Password and confirmation do not match.");
        }

        if (!errors.isEmpty()) {
            throw new ServiceException("Please fix the highlighted registration fields.", errors);
        }

        customer.setFullName(customer.getFullName().trim());
        customer.setEmail(customer.getEmail().trim().toLowerCase());
        customer.setMobile(customer.getMobile().trim());
        customer.setCompany(ValidationUtil.trimToNull(customer.getCompany()));
        customer.setAddress(customer.getAddress().trim());
        customer.setStatus(Customer.STATUS_ACTIVE);
        customer.setSegment(automationService != null
                ? automationService.resolveRecommendedSegment(customer)
                : Customer.SEGMENT_STANDARD);
        customer.setPasswordHash(PasswordUtil.hashPassword(rawPassword));
        customer.setCustomerCode("NX-" + customerDAO.getNextCodeSequence());

        Customer created = customerDAO.insert(customer);
        customerDAO.updateLastLogin(created.getId());
        recordActivity("CUSTOMER", created.getFullName(), "CUSTOMER_REGISTERED",
                "Registered self-service account " + created.getCustomerCode(), created.getId());
        if (automationService != null) {
            automationService.onCustomerRegistered(created);
        }
        return customerDAO.findById(created.getId()).orElse(created);
    }

    @Override
    public Customer login(String email, String password) throws ServiceException {
        String cleanEmail = ValidationUtil.trimToNull(email);
        if (cleanEmail == null || ValidationUtil.isBlank(password)) {
            throw new ServiceException("Please enter both email address and password.");
        }

        Customer customer = customerDAO.findByEmail(cleanEmail)
                .orElseThrow(() -> new ServiceException("Invalid email address or password."));

        if (!customer.isPortalEnabled()) {
            throw new ServiceException("Portal password has not been configured for this account. Please contact support or register.");
        }

        if (!PasswordUtil.verifyPassword(password, customer.getPasswordHash())) {
            throw new ServiceException("Invalid email address or password.");
        }

        if (!customer.isActiveStatus()) {
            throw new ServiceException("Your account is currently INACTIVE. Please contact an administrator to reactivate access.");
        }

        customerDAO.updateLastLogin(customer.getId());
        recordActivity("CUSTOMER", customer.getFullName(), "CUSTOMER_LOGIN",
                "Signed in to customer portal", customer.getId());
        return customerDAO.findById(customer.getId()).orElse(customer);
    }

    @Override
    public Customer updateOwnProfile(int customerId, String fullName, String email, String mobile,
                                     String company, String address) throws ServiceException {
        Customer existing = customerDAO.findById(customerId)
                .orElseThrow(() -> new ServiceException("Customer account not found."));
        if (!existing.isActiveStatus()) {
            throw new ServiceException("Inactive accounts cannot modify profile details.");
        }

        Map<String, String> errors = validateCustomerFields(fullName, email, mobile, company, address, customerId);
        if (!errors.isEmpty()) {
            throw new ServiceException("Please fix the highlighted profile fields.", errors);
        }

        existing.setFullName(fullName.trim());
        existing.setEmail(email.trim().toLowerCase());
        existing.setMobile(mobile.trim());
        existing.setCompany(ValidationUtil.trimToNull(company));
        existing.setAddress(address.trim());

        if (!customerDAO.update(existing)) {
            throw new ServiceException("Unable to save profile changes.");
        }

        recordActivity("CUSTOMER", existing.getFullName(), "PROFILE_UPDATED",
                "Updated personal profile details", existing.getId());
        return customerDAO.findById(customerId).orElse(existing);
    }

    @Override
    public void changeOwnPassword(int customerId, String currentPassword, String newPassword, String confirmPassword)
            throws ServiceException {
        if (ValidationUtil.isBlank(currentPassword) || ValidationUtil.isBlank(newPassword)) {
            throw new ServiceException("Current password and new password are required.");
        }
        if (newPassword.length() < 8) {
            throw new ServiceException("New password must be at least 8 characters long.");
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new ServiceException("New password and confirmation do not match.");
        }

        Customer existing = customerDAO.findById(customerId)
                .orElseThrow(() -> new ServiceException("Customer account not found."));
        if (!existing.isActiveStatus()) {
            throw new ServiceException("Inactive accounts cannot change security credentials.");
        }
        if (!existing.isPortalEnabled() || !PasswordUtil.verifyPassword(currentPassword, existing.getPasswordHash())) {
            throw new ServiceException("Current password is incorrect.");
        }

        customerDAO.updatePasswordHash(customerId, PasswordUtil.hashPassword(newPassword));
        recordActivity("CUSTOMER", existing.getFullName(), "PASSWORD_CHANGED",
                "Updated customer portal password", existing.getId());
    }

    @Override
    public List<ActivityLog> getOwnActivities(int customerId, int limit) {
        if (activityLogDAO == null || customerId <= 0) {
            return Collections.emptyList();
        }
        return activityLogDAO.findByCustomerId(customerId, limit);
    }

    private Map<String, String> validateCustomerFields(String fullName, String email, String mobile,
                                                       String company, String address, Integer excludeId) {
        Map<String, String> errors = new LinkedHashMap<>();

        String cleanName = ValidationUtil.trimToNull(fullName);
        String cleanEmail = ValidationUtil.trimToNull(email);
        String cleanMobile = ValidationUtil.trimToNull(mobile);
        String cleanAddress = ValidationUtil.trimToNull(address);
        String cleanCompany = ValidationUtil.trimToNull(company);

        if (cleanName == null || cleanName.length() < 2) {
            errors.put("fullName", "Full name must be at least 2 characters.");
        } else if (cleanName.length() > 120) {
            errors.put("fullName", "Full name cannot exceed 120 characters.");
        }

        if (cleanEmail == null || !ValidationUtil.isValidEmail(cleanEmail)) {
            errors.put("email", "Please enter a valid email address.");
        } else if (customerDAO.existsByEmail(cleanEmail, excludeId)) {
            errors.put("email", "An account with this email address already exists.");
        }

        if (cleanMobile == null || !ValidationUtil.isValidMobile(cleanMobile)) {
            errors.put("mobile", "Please enter a valid mobile number (7-15 digits).");
        } else if (customerDAO.existsByMobile(cleanMobile, excludeId)) {
            errors.put("mobile", "An account with this mobile number already exists.");
        }

        if (cleanAddress == null || cleanAddress.length() < 5) {
            errors.put("address", "Complete address must be at least 5 characters.");
        } else if (cleanAddress.length() > 500) {
            errors.put("address", "Address cannot exceed 500 characters.");
        }

        if (cleanCompany != null && cleanCompany.length() > 120) {
            errors.put("company", "Company name cannot exceed 120 characters.");
        }

        return errors;
    }

    private void recordActivity(String actorType, String actorName, String action, String description, Integer customerId) {
        if (activityLogDAO != null) {
            activityLogDAO.record(actorType, actorName, action, description, customerId, null);
        }
    }
}
