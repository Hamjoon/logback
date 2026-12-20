package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.Permission;

/**
 * Tests for {@link OptionHelper#getEnv(String)}.
 */
public class OptionHelper_getEnv_9_SBTest {

    @Test
    public void testGetEnv() {
        // ----- Normal operation: should return the same value as System.getenv -----
        String key = "PATH"; // a common environment variable that is usually defined
        String expected = System.getenv(key);
        String actual = OptionHelper.getEnv(key);
        assertEquals("OptionHelper.getEnv should return the same value as System.getenv", expected, actual);

        // ----- Security-restricted operation: System.getenv throws SecurityException -----
        SecurityManager originalSm = System.getSecurityManager();
        try {
            // Install a SecurityManager that denies access to getenv
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPermission(Permission perm) {
                    // Deny only the RuntimePermission "getenv"
                    if (perm instanceof RuntimePermission && "getenv".equals(perm.getName())) {
                        throw new SecurityException("Access to environment variables is denied");
                    }
                    // Allow all other permissions
                }
            });

            // With the restrictive SecurityManager in place, OptionHelper.getEnv must return null
            String restrictedResult = OptionHelper.getEnv("ANY_KEY_THAT_DOES_NOT_MATTER");
            assertNull("OptionHelper.getEnv should return null when System.getenv throws SecurityException", restrictedResult);
        } finally {
            // Restore the original SecurityManager to avoid side‑effects on other tests
            System.setSecurityManager(originalSm);
        }
    }
}
