package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Assume;
import org.junit.Test;

import java.security.Permission;
import java.util.PropertyPermission;

import static org.junit.Assert.*;

/**
 * Tests for {@link OptionHelper#getSystemProperty(String, String)}.
 *
 * The original test tried to install a {@link SecurityManager} to provoke a
 * {@link SecurityException}.  Since the SecurityManager API is deprecated and
 * throws {@link UnsupportedOperationException} on recent JDKs, the test now
 * guards against that situation and simply skips the SecurityManager part when
 * it cannot be installed.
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

        // -----------------------------------------------------------------
        // SecurityManager test – may be unsupported on modern JDKs.
        // -----------------------------------------------------------------
        SecurityManager originalSm = System.getSecurityManager();
        try {
            // Try to install a SecurityManager that denies property reads.
            // If the platform does not allow it, skip the remainder of the test.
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
            } catch (UnsupportedOperationException | SecurityException e) {
                // SecurityManager cannot be installed – skip this part of the test.
                Assume.assumeTrue("SecurityManager not supported on this JVM, skipping SecurityManager related assertions", false);
                return; // never reached, but keeps the compiler happy
            }

            // Even though the property exists, the SecurityException must be
            // absorbed and the default value returned.
            assertEquals("SecurityException should be absorbed and default returned",
                    defaultVal, OptionHelper.getSystemProperty(key, defaultVal));
        } finally {
            // Restore the original SecurityManager and clean up the test property.
            System.setSecurityManager(originalSm);
            System.clearProperty(key);
        }
    }
}
