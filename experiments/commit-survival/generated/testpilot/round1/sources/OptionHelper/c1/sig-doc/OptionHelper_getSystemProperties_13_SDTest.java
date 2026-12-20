package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.Properties;
import java.security.Permission;

/**
 * Tests for {@link OptionHelper#getSystemProperties()}.
 */
public class OptionHelper_getSystemProperties_13_SDTest {

    @Test
    public void testGetSystemProperties() {
        // --- Normal execution (no SecurityManager) -------------------------
        Properties normalProps = OptionHelper.getSystemProperties();
        assertNotNull("Properties object must not be null", normalProps);
        // At least one well‑known property should be present
        assertThat("System property \"java.version\" should be present",
                normalProps.getProperty("java.version"), notNullValue());

        // --- Execution with a SecurityManager that forbids property access ----
        SecurityManager originalSm = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPropertiesAccess() {
                    throw new SecurityException("Access to system properties is denied");
                }

                // Allow all other permission checks
                @Override
                public void checkPermission(Permission perm) {
                    // no‑op
                }
            });

            Properties restrictedProps = OptionHelper.getSystemProperties();
            assertNotNull("Properties object must not be null even when access is denied", restrictedProps);
            assertTrue("When a SecurityException is absorbed, the returned Properties should be empty",
                    restrictedProps.isEmpty());
        } finally {
            // Restore the original SecurityManager to avoid side effects on other tests
            System.setSecurityManager(originalSm);
        }
    }
}
