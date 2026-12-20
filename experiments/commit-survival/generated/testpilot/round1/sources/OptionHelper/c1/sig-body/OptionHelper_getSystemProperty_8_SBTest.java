package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.Permission;

public class OptionHelper_getSystemProperty_8_SBTest {

    @Test
    public void testGetSystemProperty() {
        final String key = "optionHelper.test.key";
        final String defaultVal = "default";

        // 1. Property not set → should return default
        System.clearProperty(key);
        assertEquals(defaultVal, OptionHelper.getSystemProperty(key, defaultVal));

        // 2. Property set → should return the value
        final String value = "value";
        System.setProperty(key, value);
        assertEquals(value, OptionHelper.getSystemProperty(key, defaultVal));

        // 3. SecurityException while accessing property → should return default
        SecurityManager originalSM = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPropertyAccess(String prop) {
                    if (key.equals(prop)) {
                        throw new SecurityException("Access denied for " + prop);
                    }
                }

                @Override
                public void checkPermission(Permission perm) {
                    // allow all other permissions
                }
            });

            // Even though the property is set, the SecurityManager blocks access,
            // so OptionHelper must fall back to the default value.
            assertEquals(defaultVal, OptionHelper.getSystemProperty(key, defaultVal));
        } finally {
            // Restore original security manager and clean up
            System.setSecurityManager(originalSM);
            System.clearProperty(key);
        }
    }
}
