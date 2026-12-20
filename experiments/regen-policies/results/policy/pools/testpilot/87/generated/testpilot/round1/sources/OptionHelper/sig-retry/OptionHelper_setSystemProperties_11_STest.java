package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Assume;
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
        // Save original state
        SecurityManager originalSm = System.getSecurityManager();
        String allowedKey = "allowed.key";
        String allowedValue = "allowedValue";
        String restrictedKey = "restricted.key";
        String restrictedValue = "restrictedValue";

        // Ensure clean start
        System.clearProperty(allowedKey);
        System.clearProperty(restrictedKey);

        // Mock ContextAware to capture error logging
        ContextAware mockContextAware = mock(ContextAware.class);

        // Install a SecurityManager that throws a SecurityException only for the restricted key
        SecurityManager testSm = new SecurityManager() {
            @Override
            public void checkPermission(Permission perm) {
                if (perm instanceof PropertyPermission) {
                    PropertyPermission pp = (PropertyPermission) perm;
                    if (restrictedKey.equals(pp.getName()) && "write".equals(pp.getActions())) {
                        throw new SecurityException("disallowed property");
                    }
                }
                // allow everything else
            }

            @Override
            public void checkPermission(Permission perm, Object context) {
                checkPermission(perm);
            }
        };

        boolean smSet = false;
        try {
            System.setSecurityManager(testSm);
            smSet = true;
        } catch (UnsupportedOperationException | SecurityException e) {
            // The current JVM does not allow installing a SecurityManager.
            // Skip the test in this environment.
            Assume.assumeTrue("SecurityManager cannot be installed on this JVM", false);
        }

        try {
            // Prepare properties
            Properties props = new Properties();
            props.setProperty(allowedKey, allowedValue);
            props.setProperty(restrictedKey, restrictedValue);

            // Invoke the method under test
            OptionHelper.setSystemProperties(mockContextAware, props);

            // Verify that the allowed property was set
            assertEquals("Allowed property should be set", allowedValue, System.getProperty(allowedKey));

            // Verify that the restricted property was NOT set
            assertNull("Restricted property should not be set due to SecurityException", System.getProperty(restrictedKey));

            // Verify that an error was reported to the ContextAware for the restricted key
            verify(mockContextAware, times(1)).addError(
                    argThat(msg -> msg != null && msg.contains(restrictedKey)),
                    any(SecurityException.class)
            );
        } finally {
            // Clean up: restore original SecurityManager and clear test properties
            if (smSet) {
                System.setSecurityManager(originalSm);
            }
            System.clearProperty(allowedKey);
            System.clearProperty(restrictedKey);
        }
    }
}
