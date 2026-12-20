package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_getSystemProperty_8_SDTest {

    @Test
    public void testGetSystemProperty() {
        final String testKey = "optionHelper.test.key";
        final String testValue = "testValue";
        final String defaultValue = "defaultValue";

        // --- 1. Property is present -------------------------------------------------
        // Save any existing value and ensure clean state afterwards
        String original = System.getProperty(testKey);
        try {
            System.setProperty(testKey, testValue);
            String result = OptionHelper.getSystemProperty(testKey, defaultValue);
            assertEquals("When the system property is set, the method should return its value",
                    testValue, result);
        } finally {
            // Restore original value (or clear if none)
            if (original != null) {
                System.setProperty(testKey, original);
            } else {
                System.clearProperty(testKey);
            }
        }

        // --- 2. Property is absent --------------------------------------------------
        System.clearProperty(testKey);
        String resultWhenMissing = OptionHelper.getSystemProperty(testKey, defaultValue);
        assertEquals("When the system property is missing, the default value should be returned",
                defaultValue, resultWhenMissing);

        // --- 3. SecurityException is absorbed ---------------------------------------
        SecurityManager originalSM = System.getSecurityManager();
        SecurityManager denyingSM = new SecurityManager() {
            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything else
            }

            @Override
            public void checkPropertyAccess(String key) {
                throw new SecurityException("Access to property '" + key + "' denied by test SecurityManager");
            }
        };

        try {
            System.setSecurityManager(denyingSM);
            // Any call to System.getProperty will now throw SecurityException
            String resultWhenSecured = OptionHelper.getSystemProperty("any.key", defaultValue);
            assertEquals("When a SecurityException occurs, the default value should be returned",
                    defaultValue, resultWhenSecured);
        } finally {
            // Restore the original SecurityManager regardless of test outcome
            System.setSecurityManager(originalSM);
        }
    }
}
