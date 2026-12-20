package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Assume;
import org.junit.Test;

import java.security.Permission;

import static org.junit.Assert.assertNull;

/**
 * Tests for {@link OptionHelper#getEnv(String)}.
 */
public class OptionHelper_getEnv_9_SBTest {

    @Test
    public void testGetEnv() {
        // Preserve the original SecurityManager so we can restore it after the test.
        SecurityManager originalSecurityManager = System.getSecurityManager();

        // SecurityManager that denies any getenv permission.
        SecurityManager denyingSecurityManager = new SecurityManager() {
            @Override
            public void checkPermission(Permission perm) {
                // System.getenv triggers a RuntimePermission named "getenv.<key>"
                if (perm instanceof RuntimePermission && perm.getName().startsWith("getenv.")) {
                    throw new SecurityException("Access to environment variables is denied for testing");
                }
                // Allow all other permissions.
            }

            @Override
            public void checkPermission(Permission perm, Object context) {
                checkPermission(perm);
            }
        };

        boolean securityManagerInstalled = false;
        try {
            // Attempt to install the denying SecurityManager.
            System.setSecurityManager(denyingSecurityManager);
            securityManagerInstalled = true;
        } catch (UnsupportedOperationException | SecurityException e) {
            // In modern JVMs the SecurityManager API may be disabled or unavailable.
            // Skip the test in that case – the behaviour under a real SecurityManager
            // is already verified in environments that support it.
            Assume.assumeTrue("SecurityManager not supported in this JVM, skipping test", false);
        }

        try {
            // When the SecurityManager blocks getenv, OptionHelper.getEnv should return null.
            String result = OptionHelper.getEnv("ANY_RANDOM_KEY_THAT_DOES_NOT_MATTER");
            assertNull("OptionHelper.getEnv should return null when a SecurityException is thrown", result);
        } finally {
            // Restore the original SecurityManager if we managed to install one.
            if (securityManagerInstalled) {
                System.setSecurityManager(originalSecurityManager);
            }
        }
    }
}
