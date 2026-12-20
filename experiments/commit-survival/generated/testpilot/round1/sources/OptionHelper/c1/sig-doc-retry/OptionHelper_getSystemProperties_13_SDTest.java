package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.junit.Assume;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.Properties;
import java.security.Permission;

/**
 * Tests for {@link OptionHelper#getSystemProperties()}.
 *
 * <p>The original test tried to install a {@link SecurityManager} that denies
 * access to system properties.  Since Java 17 the {@code SecurityManager}
 * API is deprecated and, starting with Java 18, {@code System#setSecurityManager}
 * throws {@link UnsupportedOperationException} when the VM is started with the
 * {@code -Djava.security.manager=allow} flag (the default).  To keep the test
 * compatible with all supported JDK versions we execute the “restricted”
 * part only when a security manager can actually be installed.</p>
 */
public class OptionHelper_getSystemProperties_13_SDTest {

    @Test
    public void testGetSystemProperties() {
        // -----------------------------------------------------------------
        // Normal execution (no SecurityManager)
        // -----------------------------------------------------------------
        Properties normalProps = OptionHelper.getSystemProperties();
        assertNotNull("Properties object must not be null", normalProps);
        // At least one well‑known property should be present
        assertThat("System property \"java.version\" should be present",
                normalProps.getProperty("java.version"), notNullValue());

        // -----------------------------------------------------------------
        // Execution with a SecurityManager that forbids property access
        // -----------------------------------------------------------------
        // If the current JVM does not allow installing a SecurityManager,
        // skip this part of the test.
        try {
            // Remember the original manager (may be null)
            SecurityManager originalSm = System.getSecurityManager();

            // Try to install a restrictive manager
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPropertiesAccess() {
                    throw new SecurityException("Access to system properties is denied");
                }

                // Allow everything else
                @Override
                public void checkPermission(Permission perm) {
                    // no‑op
                }
            });

            // If we reach this point the SecurityManager is active – run the
            // restricted test.
            Properties restrictedProps = OptionHelper.getSystemProperties();
            assertNotNull("Properties object must not be null even when access is denied",
                    restrictedProps);
            assertTrue("When a SecurityException is absorbed, the returned Properties should be empty",
                    restrictedProps.isEmpty());

            // Restore the original manager
            System.setSecurityManager(originalSm);
        } catch (UnsupportedOperationException e) {
            // The VM does not support installing a SecurityManager – skip the
            // restricted‑access assertions.
            Assume.assumeTrue("SecurityManager not supported on this JVM – skipping restricted test", false);
        } catch (SecurityException e) {
            // Some environments (e.g., CI runners) may have a security policy that
            // forbids installing a new manager.  In that case we also skip the
            // restricted part.
            Assume.assumeTrue("Cannot install custom SecurityManager – skipping restricted test", false);
        }
    }
}
