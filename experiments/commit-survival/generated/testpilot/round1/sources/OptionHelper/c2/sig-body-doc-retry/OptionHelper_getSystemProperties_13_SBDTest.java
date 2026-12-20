package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.junit.Assume;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Properties;
import java.security.Permission;
import java.util.PropertyPermission;

/**
 * Tests for {@link OptionHelper#getSystemProperties()}.
 *
 * <p>This test verifies two scenarios:
 *
 * <ul>
 *   <li>Normal operation – the method should return the real system properties.</li>
 *   <li>When a {@link SecurityException} is thrown while accessing the properties – the method
 *       must return an empty {@link Properties} instance.</li>
 * </ul>
 *
 * <p>Since the {@code SecurityManager} API is deprecated and may throw
 * {@link UnsupportedOperationException} on recent JDKs, the second scenario is executed only
 * when a security manager can be installed. If it cannot be installed, the test is skipped
 * (rather than failing).
 */
public class OptionHelper_getSystemProperties_13_SBDTest {

    @Test
    public void testGetSystemProperties() {
        // -----------------------------------------------------------------
        // 1. Normal behaviour – the real system properties should be returned
        // -----------------------------------------------------------------
        Properties normalProps = OptionHelper.getSystemProperties();
        assertNotNull("Properties object must not be null", normalProps);
        // At least one well‑known property should be present.
        assertThat("System properties should contain java.version",
                normalProps.stringPropertyNames(),
                Matchers.hasItem("java.version"));

        // -----------------------------------------------------------------
        // 2. Behaviour when a SecurityException is thrown
        // -----------------------------------------------------------------
        // Try to install a custom SecurityManager that denies property access.
        // On JDKs where SecurityManager is removed/unsupported this will throw
        // UnsupportedOperationException – in that case we simply skip the rest
        // of the test.
        SecurityManager originalSm = System.getSecurityManager();
        boolean smInstalled = false;
        try {
            System.setSecurityManager(new NoPropertySecurityManager());
            smInstalled = true;
        } catch (UnsupportedOperationException | SecurityException ignored) {
            // SecurityManager cannot be installed on this runtime.
        }

        // Skip the security‑manager part if we couldn't install it.
        Assume.assumeTrue("SecurityManager not supported – skipping SecurityException scenario", smInstalled);

        try {
            Properties restrictedProps = OptionHelper.getSystemProperties();
            assertNotNull("Properties object must not be null even on SecurityException", restrictedProps);
            assertTrue("When a SecurityException occurs, the returned Properties must be empty",
                    restrictedProps.isEmpty());
        } finally {
            // Restore the original security manager so other tests are not affected.
            System.setSecurityManager(originalSm);
        }
    }

    /**
     * A SecurityManager that denies read access to system properties, causing
     * {@link System#getProperties()} to throw a {@link SecurityException}.
     */
    private static class NoPropertySecurityManager extends SecurityManager {
        @Override
        public void checkPermission(Permission perm) {
            // Deny any attempt to read system properties.
            if (perm instanceof PropertyPermission) {
                throw new SecurityException("Access to system properties is denied by test SecurityManager");
            }
            // Allow everything else.
        }

        @Override
        public void checkPermission(Permission perm, Object context) {
            checkPermission(perm);
        }
    }
}
