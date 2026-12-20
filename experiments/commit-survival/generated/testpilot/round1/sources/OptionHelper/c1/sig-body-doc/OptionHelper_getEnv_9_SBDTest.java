package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.Permission;

/**
 * Tests for {@link OptionHelper#getEnv(String)}.
 */
public class OptionHelper_getEnv_9_SBDTest {

    /**
     * Verifies that {@code OptionHelper.getEnv} returns the value from the
     * operating system environment when no security restrictions are present,
     * and returns {@code null} when a {@link SecurityException} is thrown while
     * accessing the environment.
     */
    @Test
    public void testGetEnv() {
        // ----- Normal behaviour (no SecurityManager) -----
        String key = "PATH"; // a common environment variable; may be null on some platforms
        String expected = System.getenv(key);
        String actual = OptionHelper.getEnv(key);
        assertEquals("OptionHelper.getEnv should return the same value as System.getenv", expected, actual);

        // ----- Behaviour under a restrictive SecurityManager -----
        SecurityManager originalSm = System.getSecurityManager();
        try {
            // Install a SecurityManager that denies getenv permission
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPermission(Permission perm) {
                    // Allow everything except getenv
                    if (perm instanceof RuntimePermission && perm.getName().startsWith("getenv.")) {
                        throw new SecurityException("Access to environment variables is denied for testing");
                    }
                }

                @Override
                public void checkPermission(Permission perm, Object context) {
                    checkPermission(perm);
                }
            });

            // With the above SecurityManager, OptionHelper.getEnv must catch the
            // SecurityException and return null.
            String restrictedResult = OptionHelper.getEnv("ANY_KEY_THAT_DOES_NOT_MATTER");
            assertNull("OptionHelper.getEnv should return null when a SecurityException occurs", restrictedResult);
        } finally {
            // Restore the original SecurityManager to avoid side‑effects on other tests
            System.setSecurityManager(originalSm);
        }
    }
}
