package com.nexora.crm.service;

import com.nexora.crm.model.AdminUser;

public interface AuthService {

    AdminUser login(String username, String password) throws ServiceException;

    AdminUser updateProfile(int adminId, String fullName, String email) throws ServiceException;

    void changePassword(int adminId, String currentPassword, String newPassword, String confirmPassword)
            throws ServiceException;
}
