package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_getSystemProperty_8_SBDTest {

    @Test
    public void testGetSystemProperty() {
        // Preserve original state
        String originalValue = System.getProperty("test.key");
        SecurityManager originalSm = System.getSecurityManager();

        try {
            // -----------------------------------------------------------------
            // 1. Property is present – should return the actual value
            // -----------------------------------------------------------------
            System.setProperty("test.key", "actualValue");
            String result = OptionHelper.getSystemProperty("test.key", "defaultValue");
            assertEquals("When the property exists, its value must be returned", "actualValue", result);

            // -----------------------------------------------------------------
            // 2. Property is absent – should return the default value
            // -----------------------------------------------------------------
            System.clearProperty("test.key");
            result = OptionHelper.getSystemProperty("test.key", "defaultValue");
            assertEquals("When the property is missing, the default must be returned", "defaultValue", result);

            // -----------------------------------------------------------------
            // 3. Access is blocked by a SecurityManager – should return the default
            // -----------------------------------------------------------------
            // Install a SecurityManager that throws SecurityException for a specific key
            System.setSecurityManager(new SecurityManager() {
                private final String blockedKey = "restricted.key";

                @Override
                public void checkPropertyAccess(String key) {
                    if (blockedKey.equals(key)) {
                        throw new SecurityException("Access denied for key: " + key);
                    }
                }

                @Override
                public void checkPermission(java.security.Permission perm) {
                    // allow everything else
                }
            });

            result = OptionHelper.getSystemProperty("restricted.key", "defaultValue");
            assertEquals("When a SecurityException occurs, the default must be returned", "defaultValue", result);
        } finally {
            // Restore original environment
            if (originalValue != null) {
                System.setProperty("test.key", originalValue);
            } else {
                System.clearProperty("test.key");
            }
            System.setSecurityManager(originalSm);
        }
    }
}
