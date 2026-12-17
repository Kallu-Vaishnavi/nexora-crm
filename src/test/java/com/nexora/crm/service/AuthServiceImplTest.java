package com.nexora.crm.service;

import com.nexora.crm.dao.AdminUserDAO;
import com.nexora.crm.model.AdminUser;
import com.nexora.crm.util.PasswordUtil;
import org.junit.Before;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class AuthServiceImplTest {

    private AdminUser admin;
    private AuthService authService;

    @Before
    public void setUp() {
        admin = new AdminUser();
        admin.setId(1);
        admin.setUsername("admin");
        admin.setFullName("NEXORA Administrator");
        admin.setEmail("admin@nexoracrm.com");
        admin.setRole("ADMIN");
        admin.setActive(true);
        admin.setPasswordHash(PasswordUtil.hashPassword("Admin@123"));

        authService = new AuthServiceImpl(new AdminUserDAO() {
            @Override
            public Optional<AdminUser> findByUsername(String username) {
                return admin.getUsername().equals(username) ? Optional.of(admin) : Optional.empty();
            }

            @Override
            public Optional<AdminUser> findById(int id) {
                return admin.getId() == id ? Optional.of(admin) : Optional.empty();
            }

            @Override
            public boolean existsByEmail(String email, int excludeAdminId) {
                return admin.getId() != excludeAdminId && admin.getEmail().equalsIgnoreCase(email);
            }

            @Override
            public void updateProfile(int adminId, String fullName, String email) {
                admin.setFullName(fullName);
                admin.setEmail(email);
            }

            @Override
            public void updateLastLogin(int adminId) {
            }

            @Override
            public void updatePasswordHash(int adminId, String newPasswordHash) {
                admin.setPasswordHash(newPasswordHash);
            }
        });
    }

    @Test
    public void authenticatesValidCredentialsAndSupportsProfileAndPasswordChange() throws ServiceException {
        AdminUser loggedIn = authService.login("admin", "Admin@123");
        assertEquals("admin", loggedIn.getUsername());

        AdminUser updated = authService.updateProfile(1, "Lead Admin", "lead@nexoracrm.com");
        assertEquals("Lead Admin", updated.getFullName());
        assertEquals("lead@nexoracrm.com", updated.getEmail());

        authService.changePassword(1, "Admin@123", "NewSecure@2026", "NewSecure@2026");
        assertTrue(PasswordUtil.verifyPassword("NewSecure@2026", admin.getPasswordHash()));
    }

    @Test
    public void rejectsInvalidPassword() {
        try {
            authService.login("admin", "WrongPassword");
            fail("Expected ServiceException");
        } catch (ServiceException e) {
            assertEquals("Invalid username or password.", e.getMessage());
        }
    }
}
