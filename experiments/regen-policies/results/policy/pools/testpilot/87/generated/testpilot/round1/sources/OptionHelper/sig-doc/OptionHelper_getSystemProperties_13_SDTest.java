package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import java.util.Properties;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link OptionHelper#getSystemProperties()}.
 */
public class OptionHelper_getSystemProperties_13_SDTest {

    /**
     * Verifies that {@code OptionHelper.getSystemProperties()} returns the
     * current system properties under normal conditions and returns an empty
     * {@link Properties} instance when a {@link SecurityException} is thrown
     * while accessing the system properties.
     */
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
        try {
            System.setSecurityManager(new DenyPropertiesSecurityManager());

            Properties restrictedResult = OptionHelper.getSystemProperties();

            assertNotNull("Result under SecurityException must not be null", restrictedResult);
            assertTrue("Result should be empty when access is denied", restrictedResult.isEmpty());
        } finally {
            // Restore the original security manager to avoid side effects.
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
