package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.security.Permission;
import java.security.SecurityException;
import java.util.Properties;
import java.util.PropertyPermission;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class OptionHelper_setSystemProperties_11_STest {

    @Test
    public void testSetSystemProperties() {
        // Mock ContextAware to capture error logging
        ContextAware mockContextAware = Mockito.mock(ContextAware.class);

        // Prepare properties: one that should be set, one that we want to be denied
        Properties props = new Properties();
        String allowedKey = "test.allowed.key";
        String allowedValue = "allowedValue";
        String deniedKey = "test.denied.key";
        String deniedValue = "deniedValue";
        props.setProperty(allowedKey, allowedValue);
        props.setProperty(deniedKey, deniedValue);

        // Remember the original security manager (may be null)
        SecurityManager originalSm = System.getSecurityManager();

        // Create a security manager that throws a SecurityException for the denied key
        SecurityManager denyingSm = new SecurityManager() {
            @Override
            public void checkPermission(Permission perm) {
                // Allow everything else
                if (perm instanceof PropertyPermission) {
                    PropertyPermission pp = (PropertyPermission) perm;
                    if (pp.getName().equals(deniedKey) && pp.getActions().contains("write")) {
                        throw new SecurityException("Denied write to " + deniedKey);
                    }
                }
                // No further checks – default behaviour is to allow
            }
        };

        boolean smInstalled = false;
        try {
            System.setSecurityManager(denyingSm);
            smInstalled = true;
        } catch (UnsupportedOperationException | SecurityException ignored) {
            // In newer JDKs the security manager cannot be installed; we simply skip the
            // part of the test that relies on it.
        }

        try {
            // Invoke the method under test
            OptionHelper.setSystemProperties(mockContextAware, props);
        } finally {
            // Restore the original security manager (if we managed to replace it)
            if (smInstalled) {
                System.setSecurityManager(originalSm);
            }
        }

        // -----------------------------------------------------------------
        // Assertions that are always valid (independent of the security manager)
        // -----------------------------------------------------------------
        // Verify that the allowed property was set
        assertEquals("Allowed property should be set", allowedValue, System.getProperty(allowedKey));

        // Clean up the allowed property to avoid side‑effects on other tests
        System.clearProperty(allowedKey);

        // -----------------------------------------------------------------
        // Conditional assertions – only run when the custom security manager
        // was successfully installed.
        // -----------------------------------------------------------------
        if (smInstalled) {
            // Verify that the denied property was NOT set
            assertNull("Denied property should not be set", System.getProperty(deniedKey));

            // Verify that an error was logged for the denied property
            verify(mockContextAware, atLeastOnce()).addError(
                    argThat(msg -> msg != null && msg.contains(deniedKey) && msg.contains(deniedValue)),
                    any(SecurityException.class));
        }
    }
}
