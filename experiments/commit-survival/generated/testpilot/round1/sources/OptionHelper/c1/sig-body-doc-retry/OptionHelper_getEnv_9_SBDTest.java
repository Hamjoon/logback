package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

import java.security.Permission;

/**
 * Tests for {@link OptionHelper#getEnv(String)}.
 *
 * <p>This test verifies two behaviours of {@code OptionHelper.getEnv}:
 *
 * <ul>
 *   <li>When no {@code SecurityManager} is present, the method should return the same
 *       value as {@link System#getenv(String)}.</li>
 *   <li>When a {@code SecurityManager} blocks access to environment variables, the method
 *       must catch the resulting {@link SecurityException} and return {@code null}.</li>
 * </ul>
 *
 * <p>Since the {@code SecurityManager} API is deprecated (and may throw
 * {@link UnsupportedOperationException} on recent JDKs), the part of the test that
 * installs a restrictive {@code SecurityManager} is executed only if the platform
 * allows it. If installing a {@code SecurityManager} is not supported, the test
 * simply skips that verification instead of failing.
 */
public class OptionHelper_getEnv_9_SBDTest {

    @Test
    public void testGetEnv() {
        // -----------------------------------------------------------------
        // Normal behaviour (no SecurityManager)
        // -----------------------------------------------------------------
        String key = "PATH"; // a common environment variable; may be null on some platforms
        String expected = System.getenv(key);
        String actual = OptionHelper.getEnv(key);
        assertEquals("OptionHelper.getEnv should return the same value as System.getenv",
                expected, actual);

        // -----------------------------------------------------------------
        // Behaviour under a restrictive SecurityManager
        // -----------------------------------------------------------------
        SecurityManager originalSm = System.getSecurityManager();
        boolean securityManagerInstalled = false;

        try {
            // Attempt to install a SecurityManager that denies getenv permission.
            // On JDKs where this operation is not supported, an
            // UnsupportedOperationException will be thrown and we simply skip
            // the restrictive part of the test.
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
            securityManagerInstalled = true;

            // With the above SecurityManager, OptionHelper.getEnv must catch the
            // SecurityException and return null.
            String restrictedResult = OptionHelper.getEnv("ANY_KEY_THAT_DOES_NOT_MATTER");
            assertNull("OptionHelper.getEnv should return null when a SecurityException occurs",
                    restrictedResult);
        } catch (UnsupportedOperationException e) {
            // The platform does not allow installing a SecurityManager (e.g., JDK 17+).
            // This is acceptable; we simply skip the restrictive‑access verification.
        } finally {
            // Restore the original SecurityManager only if we successfully installed one.
            if (securityManagerInstalled) {
                System.setSecurityManager(originalSm);
            }
        }
    }
}
