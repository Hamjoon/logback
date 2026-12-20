package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.Permission;

public class OptionHelper_getSystemProperty_8_SDTest {

    @Test
    public void testGetSystemProperty() {
        final String key = "optionhelper.test.key";
        final String defaultValue = "default";

        // Ensure the property is not set.
        System.clearProperty(key);
        // 1. When the property is absent, the default value should be returned.
        assertEquals(defaultValue, OptionHelper.getSystemProperty(key, defaultValue));

        // 2. When the property is present, its value should be returned.
        final String actualValue = "value";
        System.setProperty(key, actualValue);
        assertEquals(actualValue, OptionHelper.getSystemProperty(key, defaultValue));
        System.clearProperty(key);

        // 3. When a SecurityException is thrown while accessing the property,
        //    OptionHelper must absorb it and return the default value.
        final SecurityManager originalSM = System.getSecurityManager();

        class DenySM extends SecurityManager {
            @Override
            public void checkPermission(Permission perm) {
                // allow everything else
            }

            @Override
            public void checkPropertyAccess(String k) {
                if (key.equals(k)) {
                    throw new SecurityException("Access denied for key: " + k);
                }
            }
        }

        try {
            System.setSecurityManager(new DenySM());
            // Even if we set the property, the custom SecurityManager will block access.
            System.setProperty(key, actualValue);
            assertEquals(defaultValue, OptionHelper.getSystemProperty(key, defaultValue));
        } finally {
            // Restore the original security manager and clean up.
            System.setSecurityManager(originalSM);
            System.clearProperty(key);
        }
    }
}
