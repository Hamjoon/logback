package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Properties;
import java.security.Permission;
import java.util.PropertyPermission;

/**
 * Tests for {@link OptionHelper#getSystemProperties()}.
 */
public class OptionHelper_getSystemProperties_13_SBDTest {

    /**
     * Verifies that {@code OptionHelper.getSystemProperties()} returns the real
     * system properties under normal conditions and returns an empty {@code Properties}
     * instance when a {@link SecurityException} is thrown while accessing them.
     */
    @Test
    public void testGetSystemProperties() {
        // ----- Normal behaviour -------------------------------------------------
        Properties normalProps = OptionHelper.getSystemProperties();
        assertNotNull("Properties object must not be null", normalProps);
        // At least one well‑known property should be present.
        assertThat("System properties should contain java.version",
                normalProps.stringPropertyNames(), Matchers.hasItem("java.version"));

        // ----- Behaviour when a SecurityException is thrown --------------------
        SecurityManager originalSm = System.getSecurityManager();
        try {
            System.setSecurityManager(new NoPropertySecurityManager());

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
