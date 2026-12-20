package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import java.util.Properties;
import java.security.Permission;
import static org.junit.Assert.*;

public class OptionHelper_getSystemProperties_13_SBTest {

    @Test
    public void testGetSystemProperties() {
        // ---------- Part 1: simulate a SecurityException ----------
        SecurityManager originalSm = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPermission(Permission perm) {
                    // Deny the permission required for System.getProperties()
                    // (the permission name is "getProperties")
                    if ("getProperties".equals(perm.getName())) {
                        throw new SecurityException("Access to system properties denied for test");
                    }
                }
            });

            Properties propsWhenDenied = OptionHelper.getSystemProperties();
            assertNotNull("Returned Properties should never be null", propsWhenDenied);
            assertTrue(
                "When a SecurityException occurs, an empty Properties instance must be returned",
                propsWhenDenied.isEmpty()
            );
        } finally {
            // Restore the original SecurityManager so other tests are not affected
            System.setSecurityManager(originalSm);
        }

        // ---------- Part 2: normal operation (no SecurityException) ----------
        Properties normalProps = OptionHelper.getSystemProperties();
        assertNotNull("Returned Properties should never be null", normalProps);
        // Verify that a well‑known system property is present
        String javaVersion = normalProps.getProperty("java.version");
        assertNotNull(
            "System properties should contain 'java.version' under normal conditions",
            javaVersion
        );
        // The map should not be empty
        assertFalse(
            "System properties should not be empty under normal conditions",
            normalProps.isEmpty()
        );
    }
}
