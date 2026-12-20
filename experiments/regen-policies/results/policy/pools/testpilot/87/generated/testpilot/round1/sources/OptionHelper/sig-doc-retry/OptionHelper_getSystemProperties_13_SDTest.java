package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import java.util.Properties;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link OptionHelper#getSystemProperties()}.
 *
 * <p>This test verifies two scenarios:
 * <ul>
 *   <li>Normal execution – the method should return the same properties as
 *       {@code System.getProperties()}.</li>
 *   <li>Security‑restricted execution – when a {@link SecurityException} is
 *       thrown while accessing system properties, the method must return an
 *       empty {@link Properties} instance.</li>
 * </ul>
 *
 * <p>Since the {@code SecurityManager} API is deprecated and may be disabled
 * on recent JDKs, the security‑restricted part of the test is executed only
 * when a security manager can be installed without throwing an
 * {@link UnsupportedOperationException}. If the runtime does not allow a
 * security manager, the test simply skips that part.</p>
 */
public class OptionHelper_getSystemProperties_13_SDTest {

    @Test
    public void testGetSystemProperties() {
        // -----------------------------------------------------------------
        // Normal execution – the method should return the same properties as
        // System.getProperties().
        // -----------------------------------------------------------------
        Properties sysProps = System.getProperties();
        Properties result = OptionHelper.getSystemProperties();

        assertNotNull("Result must not be null", result);
        // The returned properties should contain at least one well‑known key.
        assertThat("Result should contain a known system property",
                result, Matchers.hasKey("java.version"));
        // The size should be equal to the size of the real system properties.
        assertEquals("Result size must match System.getProperties() size",
                sysProps.size(), result.size());

        // -----------------------------------------------------------------
        // Security‑restricted execution – a SecurityManager that denies property
        // access should cause OptionHelper to return an empty Properties.
        // -----------------------------------------------------------------
        SecurityManager original = System.getSecurityManager();
        boolean securityManagerInstalled = false;

        try {
            // Attempt to install a custom SecurityManager. If the platform
            // does not support it (e.g., JDK 18+ without the legacy flag),
            // an UnsupportedOperationException will be thrown and we simply
            // skip the restricted test.
            System.setSecurityManager(new DenyPropertiesSecurityManager());
            securityManagerInstalled = true;
        } catch (UnsupportedOperationException | SecurityException ignored) {
            // SecurityManager not supported – the restricted part of the test
            // will be skipped.
        }

        if (securityManagerInstalled) {
            try {
                Properties restrictedResult = OptionHelper.getSystemProperties();

                assertNotNull("Result under SecurityException must not be null",
                        restrictedResult);
                assertTrue("Result should be empty when access is denied",
                        restrictedResult.isEmpty());
            } finally {
                // Restore the original security manager to avoid side effects.
                System.setSecurityManager(original);
            }
        } else {
            // Ensure we leave the original security manager untouched.
            System.setSecurityManager(original);
        }
    }

    /**
     * A SecurityManager that throws a {@link SecurityException} whenever
     * {@code System.getProperties()} is accessed.
     */
    private static class DenyPropertiesSecurityManager extends SecurityManager {
        @Override
        public void checkPropertiesAccess() {
            throw new SecurityException("Access to system properties denied for test");
        }

        // Allow all other permission checks.
        @Override
        public void checkPermission(java.security.Permission perm) {
            // No‑op: permit everything else.
        }
    }
}
