package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.PropertyPermission;
import java.security.Permission;

/**
 * Tests for {@link OptionHelper#getSystemProperty(String)}.
 */
public class OptionHelper_getSystemProperty_10_SBDTest {

    @Test
    public void testGetSystemProperty() {
        // -----------------------------------------------------------------
        // Normal case – the property is readable and the value is returned.
        // -----------------------------------------------------------------
        final String key = "optionhelper.test.key";
        final String expected = "testValue";
        System.setProperty(key, expected);
        try {
            assertEquals("Should return the system property value when accessible",
                    expected, OptionHelper.getSystemProperty(key));
        } finally {
            System.clearProperty(key);
        }

        // -----------------------------------------------------------------
        // Security‑restricted case – a SecurityException is thrown internally,
        // OptionHelper must swallow it and return null.
        // -----------------------------------------------------------------
        final SecurityManager originalSM = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPermission(Permission perm) {
                    // Deny read access to any system property.
                    if (perm instanceof PropertyPermission && "read".equals(perm.getActions())) {
                        throw new SecurityException("Property read denied");
                    }
                    // Allow everything else.
                }

                // JDK 8 also calls this overload; delegate to the single‑arg version.
                @Override
                public void checkPermission(Permission perm, Object context) {
                    checkPermission(perm);
                }
            });

            // Even though the property exists, the custom SecurityManager will block it.
            System.setProperty(key, expected);
            assertNull("When a SecurityException occurs, getSystemProperty must return null",
                    OptionHelper.getSystemProperty(key));
        } finally {
            // Restore the original security manager and clean up.
            System.setSecurityManager(originalSM);
            System.clearProperty(key);
        }
    }
}
