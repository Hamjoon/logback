package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_getSystemProperty_10_SBTest {

    @Test
    public void testGetSystemProperty() {
        // 1. Normal case – property exists
        String existingKey = "optionhelper.test.existing";
        String existingValue = "someValue";
        System.setProperty(existingKey, existingValue);
        try {
            assertEquals("Should return the value of an existing system property",
                    existingValue,
                    OptionHelper.getSystemProperty(existingKey));
        } finally {
            System.clearProperty(existingKey);
        }

        // 2. Property does not exist – should return null
        String missingKey = "optionhelper.test.missing";
        assertNull("Missing property should yield null",
                OptionHelper.getSystemProperty(missingKey));

        // 3. SecurityException path – install a SecurityManager that forbids access to a specific key
        String restrictedKey = "optionhelper.test.restricted";
        SecurityManager originalSm = System.getSecurityManager();
        SecurityManager restrictiveSm = new SecurityManager() {
            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything else
            }

            @Override
            public void checkPropertyAccess(String key) {
                if (restrictedKey.equals(key)) {
                    throw new SecurityException("Access denied for key: " + key);
                }
            }
        };
        try {
            System.setSecurityManager(restrictiveSm);
            // The method should catch the SecurityException and return null
            assertNull("When a SecurityException occurs, the method must return null",
                    OptionHelper.getSystemProperty(restrictedKey));
        } finally {
            // Restore original SecurityManager to avoid side‑effects for other tests
            System.setSecurityManager(originalSm);
        }
    }
}
