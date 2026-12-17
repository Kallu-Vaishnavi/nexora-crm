package com.nexora.crm.dao;

import com.nexora.crm.model.AdminUser;

import java.util.Optional;

public interface AdminUserDAO {

    Optional<AdminUser> findByUsername(String username);

    Optional<AdminUser> findById(int id);

    boolean existsByEmail(String email, int excludeAdminId);

    void updateProfile(int adminId, String fullName, String email);

    void updateLastLogin(int adminId);

    void updatePasswordHash(int adminId, String newPasswordHash);
}
