package com.nexora.crm.util;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

public class PasswordUtilTest {

    @Test
    public void hashAndVerifySuccess() {
        String hash1 = PasswordUtil.hashPassword("Admin@123");
        String hash2 = PasswordUtil.hashPassword("Admin@123");

        assertNotEquals("Each hash should use a unique random salt", hash1, hash2);
        assertTrue(hash1.startsWith("pbkdf2_sha256$"));
        assertTrue(PasswordUtil.verifyPassword("Admin@123", hash1));
        assertTrue(PasswordUtil.verifyPassword("Admin@123", hash2));
    }

    @Test
    public void verifyRejectsWrongOrMalformedHashes() {
        String hash = PasswordUtil.hashPassword("Admin@123");
        assertFalse(PasswordUtil.verifyPassword("WrongPass", hash));
        assertFalse(PasswordUtil.verifyPassword(null, hash));
        assertFalse(PasswordUtil.verifyPassword("Admin@123", null));
        assertFalse(PasswordUtil.verifyPassword("Admin@123", "invalid$hash$format"));
    }
}
