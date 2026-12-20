package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Properties;
import java.security.Permission;

public class OptionHelper_getSystemProperties_13_SBTest {

    @Test
    public void testGetSystemProperties() {
        // Normal case: should return the actual system properties
        Properties sysProps = OptionHelper.getSystemProperties();
        assertNotNull("System properties must not be null", sysProps);
        assertTrue("System properties should contain at least one entry", sysProps.size() > 0);
        assertNotNull("java.version property should be present", sysProps.getProperty("java.version"));

        // Simulate a SecurityException by installing a restrictive SecurityManager
        SecurityManager originalSm = System.getSecurityManager();
        SecurityManager denyingSm = new SecurityManager() {
            @Override
            public void checkPropertiesAccess() {
                throw new SecurityException("Access to system properties denied");
            }

            @Override
            public void checkPermission(Permission perm) {
                // Allow all other permissions
            }
        };

        try {
            System.setSecurityManager(denyingSm);
            Properties emptyProps = OptionHelper.getSystemProperties();
            assertNotNull("Returned properties must not be null even when access is denied", emptyProps);
            assertEquals("When a SecurityException occurs, an empty Properties object should be returned",
                         0, emptyProps.size());
        } finally {
            // Restore the original SecurityManager to avoid side‑effects on other tests
            System.setSecurityManager(originalSm);
        }
    }
}
