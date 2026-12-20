package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.junit.Assume;

/**
 * Fixed test for {@link OptionHelper#getSystemProperty(String, String)}.
 *
 * <p>The original test tried to install a custom {@link SecurityManager} to provoke a
 * {@link SecurityException}.  Since the SecurityManager API is deprecated and may be
 * disabled (resulting in {@link UnsupportedOperationException} when calling
 * {@code System.setSecurityManager}), the test now guards against that situation.
 * If a SecurityManager cannot be installed, the corresponding part of the test is
 * skipped rather than causing a failure.</p>
 */
public class OptionHelper_getSystemProperty_8_SDTest {

    @Test
    public void testGetSystemProperty() {
        // -----------------------------------------------------------------
        // 1. Normal case – property is present
        // -----------------------------------------------------------------
        final String key = "optionhelper.test.key";
        final String value = "theValue";
        final String defaultValue = "default";

        // make sure the property is not left over from a previous run
        System.clearProperty(key);
        System.setProperty(key, value);

        String result = OptionHelper.getSystemProperty(key, defaultValue);
        assertEquals("When the system property exists, its value must be returned",
                value, result);

        // -----------------------------------------------------------------
        // 2. Property absent – default value is returned
        // -----------------------------------------------------------------
        System.clearProperty(key);
        result = OptionHelper.getSystemProperty(key, defaultValue);
        assertEquals("When the system property is missing, the default must be returned",
                defaultValue, result);

        // -----------------------------------------------------------------
        // 3. SecurityException is absorbed – default value is returned
        // -----------------------------------------------------------------
        // The test is only meaningful if a SecurityManager can be installed.
        // On recent JDKs (e.g., JDK 21) the SecurityManager API is disabled and
        // attempting to set one throws UnsupportedOperationException.
        // In that case we simply skip this part of the test.
        SecurityManager originalSm = System.getSecurityManager();
        boolean smInstalled = false;

        try {
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPropertyAccess(String key) {
                    throw new SecurityException("access denied for testing");
                }

                // allow all other permission checks so the test does not fail for unrelated reasons
                @Override
                public void checkPermission(java.security.Permission perm) {
                    // no‑op
                }
            });
            smInstalled = true;
        } catch (UnsupportedOperationException e) {
            // SecurityManager cannot be installed on this JVM – skip the check.
            Assume.assumeTrue("SecurityManager not supported on this JVM, skipping SecurityException test", false);
        }

        if (smInstalled) {
            try {
                // The key does not matter – any attempt to read a property will throw
                result = OptionHelper.getSystemProperty("any.key", defaultValue);
                assertEquals("When a SecurityException occurs, the default must be returned",
                        defaultValue, result);
            } finally {
                // Restore the original security manager to avoid side effects on other tests
                System.setSecurityManager(originalSm);
            }
        }
    }
}
