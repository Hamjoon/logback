package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.security.Permission;

public class OptionHelper_getSystemProperty_8_SBTest {

    @Test
    public void testGetSystemProperty() {
        final String key = "optionhelper.test.key";
        final String value = "testValue";

        // 1. Property is present – should return the actual value
        System.setProperty(key, value);
        assertEquals("Should return the system property value", value,
                OptionHelper.getSystemProperty(key, "default"));

        // 2. Property is absent – should return the supplied default
        System.clearProperty(key);
        assertEquals("Should return the default when property is missing", "default",
                OptionHelper.getSystemProperty(key, "default"));

        // 3. SecurityException while accessing property – should return the default
        SecurityManager originalSM = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPropertyAccess(String prop) {
                    // Simulate a security restriction on any property access
                    throw new SecurityException("Access denied");
                }

                @Override
                public void checkPermission(Permission perm) {
                    // Allow all other permissions
                }
            });
            assertEquals("Should return the default when a SecurityException occurs", "secureDefault",
                    OptionHelper.getSystemProperty(key, "secureDefault"));
        } finally {
            // Restore the original security manager to avoid side‑effects for other tests
            System.setSecurityManager(originalSM);
        }
    }
}
