package ch.qos.logback.core.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.junit.Assume;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Properties;
import java.security.Permission;

/**
 * Tests for {@link OptionHelper#getSystemProperties()}.
 *
 * <p>This test verifies the normal behaviour of {@code OptionHelper#getSystemProperties()}
 * and also checks that the method returns an empty {@link Properties} instance when a
 * {@link SecurityException} is thrown while accessing system properties.  Because the
 * {@code SecurityManager} API is deprecated and may be disabled on recent JDKs, the
 * part of the test that installs a custom {@code SecurityManager} is executed only
 * when the runtime permits it.  If installing a {@code SecurityManager} throws an
 * {@link UnsupportedOperationException}, the restricted‑access test is skipped
 * (using {@link Assume#assumeTrue(boolean)}), ensuring the test suite remains
 * compatible with all supported Java versions.</p>
 */
public class OptionHelper_getSystemProperties_13_SDTest {

    @Test
    public void testGetSystemProperties() {
        // ---- Normal execution (no SecurityManager) ----
        Properties normalProps = OptionHelper.getSystemProperties();
        assertNotNull("Properties should never be null", normalProps);
        // At least one well‑known system property should be present.
        assertThat("System properties should contain java.version",
                normalProps.stringPropertyNames(), Matchers.hasItem("java.version"));

        // ---- Execution with a SecurityManager that forbids property access ----
        // Some JDKs (e.g. JDK 17+) disable the SecurityManager completely and
        // throw UnsupportedOperationException when setSecurityManager is called.
        // In that case we simply skip the restricted‑access part of the test.
        SecurityManager originalSm = System.getSecurityManager();
        boolean canInstallSecurityManager = true;
        try {
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPropertiesAccess() {
                    throw new SecurityException("Access to system properties is denied");
                }

                // Allow all other permission checks so the test environment stays functional.
                @Override
                public void checkPermission(Permission perm) {
                    // no‑op
                }
            });
        } catch (UnsupportedOperationException | SecurityException e) {
            // The runtime does not allow installing a SecurityManager.
            canInstallSecurityManager = false;
        }

        // If we could not install the custom SecurityManager, skip the rest of this block.
        Assume.assumeTrue("SecurityManager not supported on this JVM – skipping restricted‑access test",
                canInstallSecurityManager);

        try {
            Properties restrictedProps = OptionHelper.getSystemProperties();
            assertNotNull("Even when access is denied, a non‑null Properties object must be returned",
                    restrictedProps);
            assertTrue("When a SecurityException is caught, the returned Properties should be empty",
                    restrictedProps.isEmpty());
        } finally {
            // Restore the original SecurityManager to avoid side effects on other tests.
            System.setSecurityManager(originalSm);
        }
    }
}
