package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import java.util.Properties;
import static org.junit.Assert.*;

public class OptionHelper_getSystemProperties_13_SBTest {

    @Test
    public void testGetSystemProperties() {
        // Preserve the original security manager so we can restore it later
        SecurityManager originalSm = System.getSecurityManager();

        try {
            // -----------------------------------------------------------------
            // 1) Normal execution – no security manager installed.
            // -----------------------------------------------------------------
            Properties sysProps = System.getProperties();
            Properties result = OptionHelper.getSystemProperties();

            // The implementation returns the exact System properties object
            assertSame("Should return the same Properties instance when no SecurityException",
                    sysProps, result);

            // -----------------------------------------------------------------
            // 2) Simulate a SecurityException when accessing system properties.
            // -----------------------------------------------------------------
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPropertiesAccess() {
                    throw new SecurityException("Access to system properties denied for test");
                }

                // All other checks are delegated to the default implementation
                @Override
                public void checkPermission(java.security.Permission perm) {
                    // allow everything else
                }
            });

            // With the custom SecurityManager in place, OptionHelper should catch the
            // SecurityException and return an empty Properties object.
            Properties restrictedResult = OptionHelper.getSystemProperties();

            assertNotNull("Result must never be null even when access is denied", restrictedResult);
            assertTrue("Resulting Properties should be empty when access is denied",
                    restrictedResult.isEmpty());

            // It must not be the same instance as the real system properties
            assertNotSame("Should not return the real system properties when access is denied",
                    System.getProperties(), restrictedResult);

        } finally {
            // Restore the original security manager to avoid side‑effects for other tests
            System.setSecurityManager(originalSm);
        }
    }
}
