package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.junit.Assume;

import java.security.Permission;

/**
 * Tests for {@link OptionHelper#getSystemProperty(String)}.
 *
 * <p>The original test tried to install a {@link SecurityManager} to provoke a
 * {@link SecurityException}.  Since the SecurityManager API is deprecated and
 * may be disabled (e.g. on recent JDKs) the call to
 * {@code System.setSecurityManager(...)} can throw an
 * {@link UnsupportedOperationException}.  The test is therefore guarded so
 * that the security‑related part is executed only when a SecurityManager can
 * actually be installed; otherwise the test is skipped.</p>
 */
public class OptionHelper_getSystemProperty_10_SDTest {

    /**
     * Verifies that the method returns the actual system property value when
     * accessible and returns {@code null} when a {@link SecurityException}
     * is thrown while accessing the property.
     */
    @Test
    public void testGetSystemProperty() {
        // -----------------------------------------------------------------
        // Normal case – property is readable
        // -----------------------------------------------------------------
        final String normalKey = "optionhelper.test.normal";
        final String normalValue = "expectedValue";
        System.setProperty(normalKey, normalValue);
        try {
            assertEquals("The property value should be returned when accessible",
                    normalValue, OptionHelper.getSystemProperty(normalKey));
        } finally {
            System.clearProperty(normalKey);
        }

        // -----------------------------------------------------------------
        // Security‑exception case – property access is denied
        // -----------------------------------------------------------------
        // If the runtime does not allow installing a SecurityManager we simply
        // skip this part of the test.
        Assume.assumeTrue(isSecurityManagerSupported());

        final String secureKey = "optionhelper.test.secure";
        final String secureValue = "secretValue";
        System.setProperty(secureKey, secureValue);

        SecurityManager originalSm = System.getSecurityManager();

        // Install a SecurityManager that throws SecurityException for the secureKey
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

        try {
            // The method should swallow the SecurityException and return null
            assertNull("When a SecurityException occurs the method must return null",
                    OptionHelper.getSystemProperty(secureKey));
        } finally {
            // Restore original SecurityManager and clean up the test property
            System.setSecurityManager(originalSm);
            System.clearProperty(secureKey);
        }
    }

    /**
     * Checks whether a {@link SecurityManager} can be installed on the current
     * JVM.  On recent JDKs the operation may throw
     * {@link UnsupportedOperationException} or {@link SecurityException}.
     *
     * @return {@code true} if a SecurityManager can be set and cleared without
     *         throwing, {@code false} otherwise.
     */
    private static boolean isSecurityManagerSupported() {
        try {
            // Try to install a no‑op SecurityManager
            System.setSecurityManager(new SecurityManager() {
                @Override public void checkPermission(Permission perm) {}
            });
            // And immediately remove it again
            System.setSecurityManager(null);
            return true;
        } catch (UnsupportedOperationException | SecurityException e) {
            // The platform does not support a SecurityManager
            return false;
        }
    }
}
