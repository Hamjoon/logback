package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.junit.Assume;

import static org.junit.Assert.*;

public class OptionHelper_getEnv_9_SBDTest {

    @Test
    public void testGetEnv() {
        // 1. Normal lookup – a key that is very likely to exist on any OS.
        String existingKey = "PATH";
        String expected = System.getenv(existingKey);
        if (expected != null) {
            assertEquals(
                    "OptionHelper should return the same value as System.getenv for an existing key",
                    expected,
                    OptionHelper.getEnv(existingKey));
        }

        // 2. Lookup of a non‑existent key should return null.
        String missingKey = "THIS_ENV_VAR_SHOULD_NOT_EXIST_12345";
        assertNull(
                "OptionHelper should return null for a missing environment variable",
                OptionHelper.getEnv(missingKey));

        // 3. When a SecurityException is thrown by System.getenv, OptionHelper must swallow it and return null.
        // Setting a SecurityManager is deprecated and may be disabled (e.g., on JDK 17+ with the
        // --disable-security-manager flag). We therefore attempt to install a custom SecurityManager
        // and, if that operation is not supported, we simply skip this part of the test.
        SecurityManager original = System.getSecurityManager();
        SecurityManager testSecurityManager = new SecurityManager() {
            @Override
            public void checkPermission(java.security.Permission perm) {
                // Allow everything except getenv permissions.
                if (perm instanceof RuntimePermission && perm.getName().startsWith("getenv.")) {
                    throw new SecurityException("Access to environment variables is prohibited");
                }
            }
        };

        try {
            System.setSecurityManager(testSecurityManager);
        } catch (UnsupportedOperationException e) {
            // The runtime does not allow installing a SecurityManager; skip this verification.
            Assume.assumeTrue("SecurityManager not supported – skipping SecurityException handling test", false);
            return; // unreachable, but keeps the compiler happy
        }

        try {
            // With the custom SecurityManager in place, any call to System.getenv will throw.
            assertNull(
                    "OptionHelper should return null when a SecurityException occurs",
                    OptionHelper.getEnv(existingKey));
        } finally {
            // Restore the original security manager to avoid side effects on other tests.
            System.setSecurityManager(original);
        }
    }
}
