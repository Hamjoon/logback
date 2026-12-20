package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.junit.Assume;
import static org.junit.Assert.*;

import java.util.Properties;
import java.security.Permission;

/**
 * Fixed test for {@link OptionHelper#getSystemProperties()}.
 *
 * <p>The original test tried to install a restrictive {@link SecurityManager}
 * to provoke a {@link SecurityException}.  Since Java 17 the
 * {@code SecurityManager} API is deprecated and {@code System.setSecurityManager}
 * throws {@link UnsupportedOperationException} on many runtimes, causing the
 * test to fail before the code under test is even exercised.</p>
 *
 * <p>This version keeps the original intent but makes the security‑manager
 * part optional: if the runtime allows installing a {@code SecurityManager}
 * the fallback behaviour is verified; otherwise the test is skipped
 * (rather than failing).</p>
 */
public class OptionHelper_getSystemProperties_13_SBTest {

    @Test
    public void testGetSystemProperties() {
        // Normal case: should return the actual system properties
        Properties sysProps = OptionHelper.getSystemProperties();
        assertNotNull("System properties must not be null", sysProps);
        assertTrue("System properties should contain at least one entry", sysProps.size() > 0);
        assertNotNull("java.version property should be present", sysProps.getProperty("java.version"));

        // -----------------------------------------------------------------
        // Attempt to simulate a SecurityException by installing a restrictive
        // SecurityManager.  This may not be possible on recent JDKs; in that
        // case we simply skip the remainder of the test.
        // -----------------------------------------------------------------
        SecurityManager originalSm = System.getSecurityManager();

        SecurityManager denyingSm = new SecurityManager() {
            @Override
            public void checkPropertiesAccess() {
                throw new SecurityException("Access to system properties denied");
            }

            @Override
            public void checkPermission(Permission perm) {
                // Allow everything else
            }
        };

        boolean canInstallSecurityManager = true;
        try {
            System.setSecurityManager(denyingSm);
        } catch (UnsupportedOperationException | SecurityException e) {
            // The runtime does not allow installing a SecurityManager.
            // Skip the security‑exception branch of the test.
            canInstallSecurityManager = false;
        }

        try {
            Assume.assumeTrue("SecurityManager cannot be installed on this JVM – skipping SecurityException branch",
                    canInstallSecurityManager);

            // With the restrictive SecurityManager in place, OptionHelper should
            // catch the SecurityException and return an empty Properties instance.
            Properties emptyProps = OptionHelper.getSystemProperties();
            assertNotNull("Returned properties must not be null even when access is denied", emptyProps);
            assertEquals("When a SecurityException occurs, an empty Properties object should be returned",
                    0, emptyProps.size());
        } finally {
            // Restore the original SecurityManager (if any) to avoid side‑effects.
            try {
                System.setSecurityManager(originalSm);
            } catch (UnsupportedOperationException ignored) {
                // If the VM does not support resetting, there's nothing we can do.
            }
        }
    }
}
