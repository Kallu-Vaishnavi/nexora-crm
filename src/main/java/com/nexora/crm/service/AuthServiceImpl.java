package com.nexora.crm.service;

import com.nexora.crm.dao.AdminUserDAO;
import com.nexora.crm.dao.AdminUserDAOImpl;
import com.nexora.crm.model.AdminUser;
import com.nexora.crm.util.PasswordUtil;
import com.nexora.crm.util.ValidationUtil;

import java.util.LinkedHashMap;
import java.util.Map;

public class AuthServiceImpl implements AuthService {

    private final AdminUserDAO adminUserDAO;

    public AuthServiceImpl() {
        this(new AdminUserDAOImpl());
    }

    public AuthServiceImpl(AdminUserDAO adminUserDAO) {
        this.adminUserDAO = adminUserDAO;
    }

    @Override
    public AdminUser login(String username, String password) throws ServiceException {
        String cleanUser = ValidationUtil.trimToNull(username);
        if (cleanUser == null || ValidationUtil.isBlank(password)) {
            throw new ServiceException("Please enter both username and password.");
        }

        AdminUser admin = adminUserDAO.findByUsername(cleanUser)
                .orElseThrow(() -> new ServiceException("Invalid username or password."));

        if (!admin.isActive()) {
            throw new ServiceException("This administrator account is currently disabled.");
        }

        if (!PasswordUtil.verifyPassword(password, admin.getPasswordHash())) {
            throw new ServiceException("Invalid username or password.");
        }

        adminUserDAO.updateLastLogin(admin.getId());
        return adminUserDAO.findById(admin.getId()).orElse(admin);
    }

    @Override
    public AdminUser updateProfile(int adminId, String fullName, String email) throws ServiceException {
        String cleanName = ValidationUtil.trimToNull(fullName);
        String cleanEmail = ValidationUtil.trimToNull(email);

        Map<String, String> errors = new LinkedHashMap<>();
        if (cleanName == null || cleanName.length() < 2) {
            errors.put("fullName", "Full name must be at least 2 characters.");
        } else if (cleanName.length() > 120) {
            errors.put("fullName", "Full name cannot exceed 120 characters.");
        }
        if (cleanEmail == null || !ValidationUtil.isValidEmail(cleanEmail)) {
            errors.put("email", "Please enter a valid email address.");
        } else if (adminUserDAO.existsByEmail(cleanEmail, adminId)) {
            errors.put("email", "This email address is already used by another administrator.");
        }

        if (!errors.isEmpty()) {
            throw new ServiceException("Please fix the highlighted profile fields.", errors);
        }

        adminUserDAO.updateProfile(adminId, cleanName, cleanEmail.toLowerCase());
        return adminUserDAO.findById(adminId)
                .orElseThrow(() -> new ServiceException("Administrator account not found."));
    }

    @Override
    public void changePassword(int adminId, String currentPassword, String newPassword, String confirmPassword)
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

        AdminUser admin = adminUserDAO.findById(adminId)
                .orElseThrow(() -> new ServiceException("Administrator account not found."));

        if (!PasswordUtil.verifyPassword(currentPassword, admin.getPasswordHash())) {
            throw new ServiceException("Current password is incorrect.");
        }

        String updatedHash = PasswordUtil.hashPassword(newPassword);
        adminUserDAO.updatePasswordHash(adminId, updatedHash);
    }
}
