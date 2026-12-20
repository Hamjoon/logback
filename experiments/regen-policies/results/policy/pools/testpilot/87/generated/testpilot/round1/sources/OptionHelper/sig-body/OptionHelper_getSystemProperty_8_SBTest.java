package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_getSystemProperty_8_SBTest {

    @Test
    public void testGetSystemProperty() {
        // Preserve original security manager and any existing property
        SecurityManager originalSm = System.getSecurityManager();
        String testKey = "optionhelper.test.key";
        String testValue = "testValue";
        String defaultValue = "defaultValue";

        try {
            // Set a known system property
            System.setProperty(testKey, testValue);

            // Install a SecurityManager that denies access to a specific key
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPropertyAccess(String key) {
                    if ("optionhelper.restricted.key".equals(key)) {
                        throw new SecurityException("Access denied for key: " + key);
                    }
                    // otherwise allow
                }

                @Override
                public void checkPermission(java.security.Permission perm) {
                    // allow all other permissions
                }
            });

            // 1. Normal case – property exists and is accessible
            assertEquals("Should return the actual system property value",
                    testValue,
                    OptionHelper.getSystemProperty(testKey, defaultValue));

            // 2. Missing property – should return the supplied default
            assertEquals("Missing key should yield the default value",
                    defaultValue,
                    OptionHelper.getSystemProperty("optionhelper.missing.key", defaultValue));

            // 3. SecurityException case – access denied, should fall back to default
            assertEquals("SecurityException should cause fallback to default",
                    defaultValue,
                    OptionHelper.getSystemProperty("optionhelper.restricted.key", defaultValue));

        } finally {
            // Clean up: restore original security manager and remove test property
            System.clearProperty(testKey);
            System.setSecurityManager(originalSm);
        }
    }
}
