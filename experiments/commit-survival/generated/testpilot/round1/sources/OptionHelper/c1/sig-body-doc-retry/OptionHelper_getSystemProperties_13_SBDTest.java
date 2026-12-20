package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Assume;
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
        assertSame(
                "OptionHelper should return the same Properties object as System.getProperties()",
                systemProps,
                optionHelperProps);

        // -----------------------------------------------------------------
        // 2. SecurityException case – a SecurityManager that denies property access.
        // -----------------------------------------------------------------
        // Some JVMs (e.g. Java 17+) have deprecated the SecurityManager and
        // throw UnsupportedOperationException when trying to install one.
        // In such environments we simply skip this part of the test.
        try {
            System.setSecurityManager(null); // ensure a clean state first
        } catch (UnsupportedOperationException ignored) {
            // If we cannot even clear the manager, skip the security‑related assertions.
            return;
        }

        SecurityManager originalSecurityManager = System.getSecurityManager();
        try {
            // Try to install a custom SecurityManager that throws a SecurityException
            // when the code attempts to read system properties.
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPropertiesAccess() {
                    throw new SecurityException("Access to system properties denied by test SecurityManager");
                }

                // Allow all other permission checks so the test does not fail for unrelated reasons.
                @Override
                public void checkPermission(Permission perm) {
                    // no‑op
                }
            });
        } catch (UnsupportedOperationException e) {
            // The current JVM does not support installing a SecurityManager.
            // Skip the remainder of the security‑related test.
            Assume.assumeTrue("SecurityManager not supported – skipping security‑exception part of the test", false);
            return;
        }

        try {
            Properties result = OptionHelper.getSystemProperties();

            assertNotNull(
                    "Result should never be null even when a SecurityException occurs",
                    result);
            assertTrue(
                    "When a SecurityException is thrown, OptionHelper must return an empty Properties object",
                    result.isEmpty());
        } finally {
            // Restore the original security manager to avoid side‑effects on other tests.
            System.setSecurityManager(originalSecurityManager);
        }
    }
}
