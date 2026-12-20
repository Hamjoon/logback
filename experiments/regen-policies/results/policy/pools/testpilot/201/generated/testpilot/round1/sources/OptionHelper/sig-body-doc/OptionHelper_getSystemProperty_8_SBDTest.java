package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.Permission;

public class OptionHelper_getSystemProperty_8_SBDTest {

    @Test
    public void testGetSystemProperty() {
        final String testKey = "optionhelper.test.key";
        final String originalValue = System.getProperty(testKey);
        final String defaultValue = "default";

        try {
            // 1. Property is present → value is returned
            System.setProperty(testKey, "presentValue");
            assertEquals("presentValue", OptionHelper.getSystemProperty(testKey, defaultValue));

            // 2. Property is absent → default is returned
            System.clearProperty(testKey);
            assertEquals(defaultValue, OptionHelper.getSystemProperty(testKey, defaultValue));

            // 3. SecurityException is thrown → default is returned
            SecurityManager originalSm = System.getSecurityManager();
            try {
                System.setSecurityManager(new SecurityManager() {
                    @Override
                    public void checkPermission(Permission perm) {
                        // allow everything else
                    }

                    @Override
                    public void checkPropertyAccess(String key) {
                        if (testKey.equals(key)) {
                            throw new SecurityException("Access denied for key: " + key);
                        }
                    }
                });

                // Even if the property is set, the SecurityManager will block access
                System.setProperty(testKey, "shouldBeBlocked");
                assertEquals(defaultValue, OptionHelper.getSystemProperty(testKey, defaultValue));
            } finally {
                System.setSecurityManager(originalSm);
            }
        } finally {
            // Restore original system property state
            if (originalValue != null) {
                System.setProperty(testKey, originalValue);
            } else {
                System.clearProperty(testKey);
            }
        }
    }
}
