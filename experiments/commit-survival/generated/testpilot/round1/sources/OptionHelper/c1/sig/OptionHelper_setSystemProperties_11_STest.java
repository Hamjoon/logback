package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.security.Permission;
import java.util.Properties;
import java.util.PropertyPermission;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class OptionHelper_setSystemProperties_11_STest {

    @Test
    public void testSetSystemProperties() {
        // Prepare a mock ContextAware to capture error logging
        ContextAware mockContextAware = Mockito.mock(ContextAware.class);

        // Prepare properties: one that should be set, one that will be denied by the SecurityManager
        Properties props = new Properties();
        String allowedKey = "test.allowed.key";
        String allowedValue = "allowedValue";
        String deniedKey = "test.denied.key";
        String deniedValue = "deniedValue";
        props.setProperty(allowedKey, allowedValue);
        props.setProperty(deniedKey, deniedValue);

        // Save original security manager (may be null) and install a custom one
        SecurityManager originalSm = System.getSecurityManager();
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
                // delegate to the default implementation for other checks
                // (which may be a no‑op if no manager is installed)
            }
        };
        System.setSecurityManager(denyingSm);

        try {
            // Invoke the method under test
            OptionHelper.setSystemProperties(mockContextAware, props);
        } finally {
            // Restore original security manager regardless of test outcome
            System.setSecurityManager(originalSm);
        }

        // Verify that the allowed property was set
        assertEquals("Allowed property should be set", allowedValue, System.getProperty(allowedKey));

        // Verify that the denied property was NOT set
        assertNull("Denied property should not be set", System.getProperty(deniedKey));

        // Verify that an error was logged for the denied property
        verify(mockContextAware, atLeastOnce()).addError(
                argThat(msg -> msg != null && msg.contains(deniedKey) && msg.contains(deniedValue)),
                any(SecurityException.class));

        // Clean up the allowed property to avoid side‑effects on other tests
        System.clearProperty(allowedKey);
    }
}
