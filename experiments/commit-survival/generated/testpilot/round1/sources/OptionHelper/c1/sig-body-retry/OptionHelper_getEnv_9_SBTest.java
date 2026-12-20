package ch.qos.logback.core.util;

import org.junit.Test;
import org.junit.Assume;
import static org.junit.Assert.*;

public class OptionHelper_getEnv_9_SBTest {

    @Test
    public void testGetEnv() {
        // ----- Normal behavior: should return the same value as System.getenv -----
        String key = "PATH"; // a common environment variable; may be null on some platforms
        String expected = System.getenv(key);
        String actual = OptionHelper.getEnv(key);
        assertEquals("OptionHelper.getEnv should return the same value as System.getenv", expected, actual);

        // ----- SecurityException path: try to install a SecurityManager that denies getenv -----
        // In recent JDKs (>= 19) setting a SecurityManager throws UnsupportedOperationException
        // because the feature is deprecated and may be removed. We therefore attempt to set it
        // and, if that fails, simply skip this part of the test.
        SecurityManager original = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPermission(java.security.Permission perm) {
                    // Deny any permission that tries to read an environment variable
                    if (perm instanceof RuntimePermission && perm.getName().startsWith("getenv.")) {
                        throw new SecurityException("Access to environment variables is denied");
                    }
                }

                @Override
                public void checkPermission(java.security.Permission perm, Object context) {
                    checkPermission(perm);
                }
            });
        } catch (UnsupportedOperationException e) {
            // The runtime does not allow installing a SecurityManager – skip the SecurityException branch.
            Assume.assumeTrue("SecurityManager not supported in this JDK, skipping SecurityException test", false);
            return; // unreachable, but keeps the compiler happy
        }

        try {
            // With the restrictive SecurityManager in place, OptionHelper.getEnv must return null
            String result = OptionHelper.getEnv("ANY_NON_EXISTENT_KEY");
            assertNull("When a SecurityException is thrown, getEnv should return null", result);
        } finally {
            // Restore the original SecurityManager to avoid side‑effects on other tests
            System.setSecurityManager(original);
        }
    }
}
