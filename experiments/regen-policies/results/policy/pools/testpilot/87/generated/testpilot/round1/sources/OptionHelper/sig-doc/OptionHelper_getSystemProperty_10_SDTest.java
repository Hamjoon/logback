package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.Permission;

/**
 * Tests for {@link OptionHelper#getSystemProperty(String)}.
 */
public class OptionHelper_getSystemProperty_10_SDTest {

    /**
     * Verifies that the method returns the actual system property value when
     * accessible and returns {@code null} when a {@link SecurityException}
     * is thrown while accessing the property.
     */
    @Test
    public void testGetSystemProperty() {
        // -----------------------------------------------------------------
        // Normal case – property is readable
        // -----------------------------------------------------------------
        final String normalKey = "optionhelper.test.normal";
        final String normalValue = "expectedValue";
        System.setProperty(normalKey, normalValue);
        try {
            assertEquals("The property value should be returned when accessible",
                    normalValue, OptionHelper.getSystemProperty(normalKey));
        } finally {
            System.clearProperty(normalKey);
        }

        // -----------------------------------------------------------------
        // Security‑exception case – property access is denied
        // -----------------------------------------------------------------
        final String secureKey = "optionhelper.test.secure";
        final String secureValue = "secretValue";
        System.setProperty(secureKey, secureValue);

        SecurityManager originalSm = System.getSecurityManager();
        // Install a SecurityManager that throws SecurityException for the secureKey
        System.setSecurityManager(new SecurityManager() {
            @Override
            public void checkPermission(Permission perm) {
                // allow everything else
            }

            @Override
            public void checkPropertyAccess(String key) {
                if (secureKey.equals(key)) {
                    throw new SecurityException("Access denied for key: " + key);
                }
            }
        });

        try {
            // The method should swallow the SecurityException and return null
            assertNull("When a SecurityException occurs the method must return null",
                    OptionHelper.getSystemProperty(secureKey));
        } finally {
            // Restore original SecurityManager and clean up the test property
            System.setSecurityManager(originalSm);
            System.clearProperty(secureKey);
        }
    }
}
