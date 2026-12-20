package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import java.util.Properties;
import java.security.Permission;

import static org.junit.Assert.*;

public class OptionHelper_getSystemProperties_13_SBTest {

    @Test
    public void testGetSystemProperties() {
        // Preserve the original security manager so we can restore it later
        final SecurityManager originalSm = System.getSecurityManager();

        try {
            // -----------------------------------------------------------------
            // 1) Normal execution – no security manager installed.
            // -----------------------------------------------------------------
            Properties sysProps = System.getProperties();
            Properties result = OptionHelper.getSystemProperties();

            // The implementation returns the exact System properties object
            assertSame(
                    "Should return the same Properties instance when no SecurityException",
                    sysProps, result);

            // -----------------------------------------------------------------
            // 2) Simulate a SecurityException when accessing system properties.
            // -----------------------------------------------------------------
            // The SecurityManager API is deprecated and may be disabled on recent JDKs.
            // We therefore try to install a custom SecurityManager and, if that fails,
            // we simply skip this part of the test (the behaviour is already verified
            // by the first part).
            boolean smSupported = true;
            try {
                System.setSecurityManager(new SecurityManager() {
                    @Override
                    public void checkPropertiesAccess() {
                        throw new SecurityException("Access to system properties denied for test");
                    }

                    // Allow everything else
                    @Override
                    public void checkPermission(Permission perm) {
                        // no‑op
                    }
                });
            } catch (UnsupportedOperationException | SecurityException e) {
                // SecurityManager cannot be installed on this JVM – skip the restricted test.
                smSupported = false;
            }

            if (smSupported) {
                // With the custom SecurityManager in place, OptionHelper should catch the
                // SecurityException and return an empty Properties object.
                Properties restrictedResult = OptionHelper.getSystemProperties();

                assertNotNull(
                        "Result must never be null even when access is denied",
                        restrictedResult);
                assertTrue(
                        "Resulting Properties should be empty when access is denied",
                        restrictedResult.isEmpty());

                // It must not be the same instance as the real system properties
                assertNotSame(
                        "Should not return the real system properties when access is denied",
                        System.getProperties(), restrictedResult);
            }

        } finally {
            // Restore the original security manager to avoid side‑effects for other tests
            try {
                System.setSecurityManager(originalSm);
            } catch (UnsupportedOperationException ignored) {
                // If the platform does not support SecurityManager, nothing to restore.
            }
        }
    }
}
