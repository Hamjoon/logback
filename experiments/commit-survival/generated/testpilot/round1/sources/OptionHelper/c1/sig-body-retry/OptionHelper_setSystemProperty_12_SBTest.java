package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Assume;
import org.junit.Test;

import static org.junit.Assert.*;

import org.mockito.Mockito;

/**
 * Fixed test for {@link OptionHelper#setSystemProperty(ContextAware, String, String)}.
 *
 * <p>The original test tried to install a {@link SecurityManager} to provoke a
 * {@link SecurityException}.  Since the SecurityManager API is deprecated and
 * may be disabled (e.g. on JDK 17+ it throws {@code UnsupportedOperationException}
 * when {@code System.setSecurityManager} is called), the test now first checks
 * whether a SecurityManager can be installed.  If it cannot, the part of the
 * test that verifies the handling of a {@code SecurityException} is skipped,
 * allowing the test suite to run on all supported JDK versions.</p>
 */
public class OptionHelper_setSystemProperty_12_SBTest {

    @Test
    public void testSetSystemProperty() {
        // ---------- successful property set ----------
        String key = "optionHelper.test.key";
        String value = "testValue";
        System.clearProperty(key);
        ContextAware caSuccess = Mockito.mock(ContextAware.class);

        OptionHelper.setSystemProperty(caSuccess, key, value);

        assertEquals("System property should be set", value, System.getProperty(key));
        Mockito.verify(caSuccess, Mockito.never())
               .addError(Mockito.anyString(), Mockito.any(Throwable.class));

        // ---------- property set that triggers SecurityException ----------
        // Determine whether we can install a SecurityManager on this JVM.
        boolean canInstallSecurityManager = true;
        SecurityManager originalSM = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPermission(java.security.Permission perm) {
                    // No‑op – we only care about PropertyPermission checks below.
                }

                @Override
                public void checkPermission(java.security.Permission perm, Object context) {
                    // No‑op – same as above.
                }
            });
        } catch (UnsupportedOperationException | SecurityException e) {
            // The runtime does not allow installing a SecurityManager.
            canInstallSecurityManager = false;
        } finally {
            // Restore the original manager if we managed to set a new one.
            if (canInstallSecurityManager) {
                System.setSecurityManager(originalSM);
            }
        }

        // If a SecurityManager cannot be installed, skip the remainder of the test.
        Assume.assumeTrue("SecurityManager not supported on this JVM – skipping SecurityException branch", canInstallSecurityManager);

        // At this point we know a SecurityManager can be installed, so we perform the
        // actual test that expects a SecurityException when trying to write a
        // protected system property.
        String secKey = "optionHelper.test.secKey";
        System.clearProperty(secKey);

        try {
            // Install a SecurityManager that denies write access to the specific property.
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPermission(java.security.Permission perm) {
                    // Allow everything except the targeted property write.
                    if (perm instanceof java.util.PropertyPermission) {
                        if (perm.getName().equals(secKey) && perm.getActions().contains("write")) {
                            throw new SecurityException("Denied");
                        }
                    }
                }

                @Override
                public void checkPermission(java.security.Permission perm, Object context) {
                    // Same logic for the overloaded method.
                    checkPermission(perm);
                }
            });

            ContextAware caFailure = Mockito.mock(ContextAware.class);
            OptionHelper.setSystemProperty(caFailure, secKey, "someValue");

            // Property should not be set because of the SecurityException.
            assertNull("System property must not be set when SecurityException occurs",
                       System.getProperty(secKey));

            // Verify that an error was reported to the ContextAware instance.
            Mockito.verify(caFailure).addError(
                    Mockito.contains("Failed to set system property [" + secKey + "]"),
                    Mockito.any(SecurityException.class));
        } finally {
            // Restore the original security manager to avoid side‑effects on other tests.
            System.setSecurityManager(originalSM);
        }
    }
}
