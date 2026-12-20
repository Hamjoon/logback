package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.junit.Assume;

import static org.junit.Assert.*;

import java.security.Permission;

/**
 * Fixed test for {@link OptionHelper#getSystemProperty(String)}.
 *
 * <p>The original test tried to install a {@link SecurityManager} to provoke a
 * {@link SecurityException}.  In recent JDK versions the security manager is
 * deprecated and {@code System.setSecurityManager(..)} may throw an
 * {@link UnsupportedOperationException}.  The test now guards against that
 * situation and simply skips the security‑manager part when it is not
 * supported.</p>
 */
public class OptionHelper_getSystemProperty_10_SDTest {

    @Test
    public void testGetSystemProperty() {
        // ----- Normal property retrieval -----
        String normalKey = "optionhelper.test.key";
        String normalValue = "testValue";
        System.setProperty(normalKey, normalValue);
        try {
            assertEquals("Should return the value set in the system properties",
                    normalValue, OptionHelper.getSystemProperty(normalKey));
        } finally {
            System.clearProperty(normalKey);
        }

        // property not present -> should return null
        assertNull("Missing property must yield null", OptionHelper.getSystemProperty(normalKey));

        // ----- SecurityException handling -----
        final String secureKey = "optionhelper.secure.key";
        System.setProperty(secureKey, "shouldNotBeReturned");

        // Remember the original security manager (may be null)
        SecurityManager originalSm = System.getSecurityManager();

        try {
            // Try to install a custom SecurityManager that denies access to
            // the specific key. If the platform does not allow installing a
            // SecurityManager we skip this part of the test.
            try {
                System.setSecurityManager(new SecurityManager() {
                    @Override
                    public void checkPermission(Permission perm) {
                        // allow everything else
                    }

                    @Override
                    public void checkPropertyAccess(String key) {
                        if (secureKey.equals(key)) {
                            throw new SecurityException("Access denied for key: " + key);
                        }
                    }
                });
            } catch (UnsupportedOperationException | SecurityException e) {
                // SecurityManager cannot be installed on this JVM – skip the
                // SecurityException branch of the test.
                Assume.assumeTrue("SecurityManager not supported on this JVM, skipping security test", false);
                return; // never reached because assumeTrue aborts the test
            }

            // OptionHelper must absorb the SecurityException and return null
            assertNull("SecurityException must be absorbed and result in null",
                    OptionHelper.getSystemProperty(secureKey));
        } finally {
            // Restore the original security manager (if any) and clean up the property
            System.setSecurityManager(originalSm);
            System.clearProperty(secureKey);
        }
    }
}
