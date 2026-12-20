package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Properties;
import java.security.Permission;

/**
 * Tests for {@link OptionHelper#getSystemProperties()}.
 * The method should return the JVM system properties when no security
 * restriction is present and an empty {@link Properties} instance when a
 * {@link SecurityException} is thrown.
 */
public class OptionHelper_getSystemProperties_13_SBTest {

    @Test
    public void testGetSystemProperties() {
        // -----------------------------------------------------------------
        // 1. Normal execution – no SecurityManager interfering.
        // -----------------------------------------------------------------
        Properties sysProps = System.getProperties();               // the real system properties
        Properties result = OptionHelper.getSystemProperties();    // should return the same object
        assertSame("When no security restriction, the returned Properties must be the same as System.getProperties()", 
                   sysProps, result);

        // -----------------------------------------------------------------
        // 2. Simulate a SecurityException when accessing system properties.
        // -----------------------------------------------------------------
        SecurityManager originalSM = System.getSecurityManager();
        try {
            // Install a SecurityManager that throws SecurityException on property access.
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPropertiesAccess() {
                    throw new SecurityException("Access to system properties denied for test");
                }

                // Allow all other permission checks so the test environment stays functional.
                @Override
                public void checkPermission(Permission perm) {
                    // no-op
                }
            });

            Properties restrictedResult = OptionHelper.getSystemProperties();

            assertNotNull("When a SecurityException occurs, the method must return a non‑null Properties object", 
                          restrictedResult);
            assertTrue("When a SecurityException occurs, the returned Properties must be empty", 
                       restrictedResult.isEmpty());

        } finally {
            // Restore the original SecurityManager to avoid side effects on other tests.
            System.setSecurityManager(originalSM);
        }
    }
}
