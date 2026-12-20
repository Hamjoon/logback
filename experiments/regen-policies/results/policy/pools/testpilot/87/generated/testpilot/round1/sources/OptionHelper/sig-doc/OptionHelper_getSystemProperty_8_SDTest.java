package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.Permission;
import java.util.PropertyPermission;

/**
 * Tests for {@link OptionHelper#getSystemProperty(String, String)}.
 */
public class OptionHelper_getSystemProperty_8_SDTest {

    @Test
    public void testGetSystemProperty() {
        final String key = "optionhelper.test.prop";
        final String value = "someValue";
        final String defaultVal = "defaultValue";

        // Ensure the property is not present initially.
        System.clearProperty(key);
        assertEquals("When the property is absent the default should be returned",
                defaultVal, OptionHelper.getSystemProperty(key, defaultVal));

        // Set the property and verify the real value is returned.
        System.setProperty(key, value);
        assertEquals("When the property is present its value should be returned",
                value, OptionHelper.getSystemProperty(key, defaultVal));

        // Install a SecurityManager that throws SecurityException on any property read.
        SecurityManager originalSm = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPermission(Permission perm) {
                    // Allow everything except property reads.
                    if (perm instanceof PropertyPermission) {
                        throw new SecurityException("Access to system properties denied");
                    }
                }
            });

            // Even though the property exists, the SecurityException must be absorbed
            // and the default value returned.
            assertEquals("SecurityException should be absorbed and default returned",
                    defaultVal, OptionHelper.getSystemProperty(key, defaultVal));
        } finally {
            // Restore the original SecurityManager and clean up.
            System.setSecurityManager(originalSm);
            System.clearProperty(key);
        }
    }
}
