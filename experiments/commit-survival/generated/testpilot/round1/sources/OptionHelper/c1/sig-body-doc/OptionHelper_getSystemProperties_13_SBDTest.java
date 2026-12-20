package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import java.security.Permission;
import java.util.Properties;

import static org.junit.Assert.*;

public class OptionHelper_getSystemProperties_13_SBDTest {

    @Test
    public void testGetSystemProperties() {
        // -----------------------------------------------------------------
        // 1. Normal case – no security manager interference.
        // -----------------------------------------------------------------
        Properties systemProps = System.getProperties();
        Properties optionHelperProps = OptionHelper.getSystemProperties();

        // OptionHelper should simply return the same Properties instance.
        assertSame("OptionHelper should return the same Properties object as System.getProperties()", 
                   systemProps, optionHelperProps);

        // -----------------------------------------------------------------
        // 2. SecurityException case – a SecurityManager that denies property access.
        // -----------------------------------------------------------------
        SecurityManager originalSecurityManager = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPropertiesAccess() {
                    throw new SecurityException("Access to system properties denied by test SecurityManager");
                }

                // Allow all other permission checks so the test does not fail for unrelated reasons.
                @Override
                public void checkPermission(Permission perm) {
                    // no-op
                }
            });

            Properties result = OptionHelper.getSystemProperties();

            assertNotNull("Result should never be null even when a SecurityException occurs", result);
            assertTrue("When a SecurityException is thrown, OptionHelper must return an empty Properties object",
                       result.isEmpty());

        } finally {
            // Restore the original security manager to avoid side‑effects on other tests.
            System.setSecurityManager(originalSecurityManager);
        }
    }
}
