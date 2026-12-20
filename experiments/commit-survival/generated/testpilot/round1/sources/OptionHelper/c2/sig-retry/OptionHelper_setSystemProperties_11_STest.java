package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Assume;
import org.junit.Test;
import org.mockito.Mockito;

import java.security.Permission;
import java.util.Properties;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class OptionHelper_setSystemProperties_11_STest {

    /**
     * Verifies that {@link OptionHelper#setSystemProperties(ContextAware, Properties)} sets
     * each property on the JVM and, when a {@link SecurityException} is thrown for a particular
     * key, reports the problem via {@link ContextAware#addError(String, Throwable)} while
     * still setting the remaining properties.
     *
     * <p>This test adapts to JDK versions where installing a {@link SecurityManager}
     * is no longer supported (e.g., JDK 21+). If a {@link SecurityManager} cannot be
     * installed, the test is skipped using {@link Assume#assumeTrue(boolean)}.</p>
     */
    @Test
    public void testSetSystemProperties() {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        ContextAware contextAware = mock(ContextAware.class);

        Properties props = new Properties();
        props.setProperty("allowed.key", "allowedValue");
        props.setProperty("blocked.key", "blockedValue");

        // Preserve original system properties so we can restore them later
        String originalAllowed = System.getProperty("allowed.key");
        String originalBlocked = System.getProperty("blocked.key");

        // Save the original SecurityManager (may be null)
        SecurityManager originalSm = System.getSecurityManager();

        // Try to install a SecurityManager that blocks writes to "blocked.key".
        // If the platform does not allow installing a SecurityManager (e.g.,
        // JDK 21+ throws UnsupportedOperationException), skip the test.
        boolean smInstalled = false;
        try {
            class TestSecurityManager extends SecurityManager {
                private final String blockedKey;
                TestSecurityManager(String blockedKey) { this.blockedKey = blockedKey; }

                @Override
                public void checkPermission(Permission perm) {
                    if (perm instanceof java.util.PropertyPermission) {
                        java.util.PropertyPermission pp = (java.util.PropertyPermission) perm;
                        if (pp.getName().equals(blockedKey) && pp.getActions().contains("write")) {
                            throw new SecurityException("blocked");
                        }
                    }
                    // allow everything else
                }

                @Override
                public void checkPermission(Permission perm, Object context) {
                    checkPermission(perm);
                }
            }
            System.setSecurityManager(new TestSecurityManager("blocked.key"));
            smInstalled = true;
        } catch (UnsupportedOperationException | SecurityException e) {
            // Platform does not support installing a SecurityManager – skip the test.
            Assume.assumeTrue("SecurityManager not supported on this JDK; skipping test.", false);
        }

        try {
            // -----------------------------------------------------------------
            // Act
            // -----------------------------------------------------------------
            OptionHelper.setSystemProperties(contextAware, props);

            // -----------------------------------------------------------------
            // Assert
            // -----------------------------------------------------------------
            // allowed.key should have been set successfully
            assertEquals("allowedValue", System.getProperty("allowed.key"));

            // blocked.key should NOT have been set because of the SecurityException
            assertNull("blocked.key should not be set due to security restriction", System.getProperty("blocked.key"));

            // An error must have been reported for the blocked property
            verify(contextAware, times(1))
                    .addError(contains("blocked.key"), any(SecurityException.class));

            // No error should be reported for the allowed property
            verify(contextAware, never())
                    .addError(contains("allowed.key"), any(Throwable.class));

        } finally {
            // -----------------------------------------------------------------
            // Cleanup
            // -----------------------------------------------------------------
            // Restore original system properties
            if (originalAllowed != null) {
                System.setProperty("allowed.key", originalAllowed);
            } else {
                System.clearProperty("allowed.key");
            }
            if (originalBlocked != null) {
                System.setProperty("blocked.key", originalBlocked);
            } else {
                System.clearProperty("blocked.key");
            }

            // Restore the original SecurityManager (if we managed to install one)
            if (smInstalled) {
                System.setSecurityManager(originalSm);
            }
        }
    }
}
