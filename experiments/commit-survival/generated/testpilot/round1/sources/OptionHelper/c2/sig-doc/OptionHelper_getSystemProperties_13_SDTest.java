package ch.qos.logback.core.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Properties;
import java.security.Permission;

/**
 * Tests for {@link OptionHelper#getSystemProperties()}.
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
        SecurityManager originalSm = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPropertiesAccess() {
                    throw new SecurityException("Access to system properties is denied");
                }

                // Allow all other permission checks so the test environment stays functional.
                @Override
                public void checkPermission(Permission perm) {
                    // no-op
                }
            });

            Properties restrictedProps = OptionHelper.getSystemProperties();
            assertNotNull("Even when access is denied, a non‑null Properties object must be returned", restrictedProps);
            assertTrue("When a SecurityException is caught, the returned Properties should be empty",
                    restrictedProps.isEmpty());

        } finally {
            // Restore the original SecurityManager to avoid side effects on other tests.
            System.setSecurityManager(originalSm);
        }
    }
}
