package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.junit.Assume;
import static org.junit.Assert.*;

import java.security.Permission;

/**
 * Tests for {@link OptionHelper#getEnv(String)}.
 *
 * <p>
 * The original test tried to install a {@link SecurityManager} to provoke a
 * {@link SecurityException} from {@code System.getenv}.  Since the
 * {@code SecurityManager} API is deprecated and {@code System#setSecurityManager}
 * throws {@link UnsupportedOperationException} on recent JDKs, the test now
 * guards the security‑restricted part with a runtime check and skips it when
 * a security manager cannot be installed.
 * </p>
 */
public class OptionHelper_getEnv_9_SBTest {

    /**
     * A minimal {@link SecurityManager} that denies the {@code "getenv"} runtime
     * permission while allowing everything else.
     */
    private static final class DenyEnvSecurityManager extends SecurityManager {
        @Override
        public void checkPermission(Permission perm) {
            // Deny only the RuntimePermission "getenv"
            if (perm instanceof RuntimePermission && "getenv".equals(perm.getName())) {
                throw new SecurityException("Access to environment variables is denied");
            }
            // Allow all other permissions
        }
    }

    @Test
    public void testGetEnv() {
        // ----- Normal operation: should return the same value as System.getenv -----
        String key = "PATH"; // a common environment variable that is usually defined
        String expected = System.getenv(key);
        String actual = OptionHelper.getEnv(key);
        assertEquals("OptionHelper.getEnv should return the same value as System.getenv",
                expected, actual);

        // ----- Security‑restricted operation: System.getenv throws SecurityException -----
        // Save the current SecurityManager (may be null)
        SecurityManager originalSm = System.getSecurityManager();

        try {
            // Try to install a restrictive SecurityManager.
            // If the platform does not support it (e.g. JDK 17+), skip this part.
            try {
                System.setSecurityManager(new DenyEnvSecurityManager());
            } catch (UnsupportedOperationException e) {
                // SecurityManager cannot be set on this JVM – skip the restricted test.
                Assume.assumeTrue("SecurityManager not supported; skipping restricted part of the test", false);
                return; // unreachable, but keeps the compiler happy
            }

            // With the restrictive SecurityManager in place, OptionHelper.getEnv must return null
            String restrictedResult = OptionHelper.getEnv("ANY_KEY_THAT_DOES_NOT_MATTER");
            assertNull("OptionHelper.getEnv should return null when System.getenv throws SecurityException",
                    restrictedResult);
        } finally {
            // Restore the original SecurityManager to avoid side‑effects on other tests
            System.setSecurityManager(originalSm);
        }
    }
}
