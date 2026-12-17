package com.nexora.crm.util;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class ValidationUtilTest {

    @Test
    public void validatesEmailsCorrectly() {
        assertTrue(ValidationUtil.isValidEmail("aarav.mehta@vertexlabs.io"));
        assertTrue(ValidationUtil.isValidEmail("user+crm@sub.domain.com"));
        assertFalse(ValidationUtil.isValidEmail("invalid-email"));
        assertFalse(ValidationUtil.isValidEmail("user@domain"));
        assertFalse(ValidationUtil.isValidEmail(null));
    }

    @Test
    public void validatesMobileNumbersCorrectly() {
        assertTrue(ValidationUtil.isValidMobile("+91 98201 44120"));
        assertTrue(ValidationUtil.isValidMobile("+1 (415) 890-3342"));
        assertFalse(ValidationUtil.isValidMobile("12345"));
        assertFalse(ValidationUtil.isValidMobile("abc-1234567"));
        assertFalse(ValidationUtil.isValidMobile(null));
    }

    @Test
    public void normalizesStatusAndParsesPositiveIntegers() {
        assertEquals("INACTIVE", ValidationUtil.normalizeStatus("inactive"));
        assertEquals("ACTIVE", ValidationUtil.normalizeStatus("ACTIVE"));
        assertEquals("ACTIVE", ValidationUtil.normalizeStatus("unknown"));

        assertEquals(Integer.valueOf(42), ValidationUtil.parsePositiveInt(" 42 "));
        assertNull(ValidationUtil.parsePositiveInt("0"));
        assertNull(ValidationUtil.parsePositiveInt("-5"));
        assertNull(ValidationUtil.parsePositiveInt("abc"));
    }

    @Test
    public void escapesCsvFieldsSafely() {
        assertEquals("Simple", ValidationUtil.escapeCsv("Simple"));
        assertEquals("\"Mumbai, India\"", ValidationUtil.escapeCsv("Mumbai, India"));
        assertEquals("\"He said \"\"Hello\"\"\"", ValidationUtil.escapeCsv("He said \"Hello\""));
    }

    @Test
    public void parsesCsvLinesNormalizesSegmentsAndEscapesJson() {
        var cols = ValidationUtil.parseCsvLine("Meera,meera@io,+91 98400,\"44 MG Rd, Bengaluru\",ENTERPRISE");
        assertEquals(5, cols.size());
        assertEquals("44 MG Rd, Bengaluru", cols.get(3));
        assertEquals("VIP", ValidationUtil.normalizeSegment("vip"));
        assertEquals("STANDARD", ValidationUtil.normalizeSegment("unknown"));
        assertEquals("Line1\\n\\\"Quoted\\\"", ValidationUtil.escapeJson("Line1\n\"Quoted\""));
    }
}
