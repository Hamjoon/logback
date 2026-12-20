package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_getSystemProperty_10_SBDTest {

    @Test
    public void testGetSystemProperty() {
        // ----- Normal case: property is readable -----
        String normalKey = "optionHelper.test.key";
        String normalValue = "testValue";
        System.setProperty(normalKey, normalValue);
        try {
            assertEquals("Should return the system property value when accessible",
                    normalValue, OptionHelper.getSystemProperty(normalKey));
        } finally {
            System.clearProperty(normalKey);
        }

        // ----- SecurityException case: property access is denied -----
        String secureKey = "optionHelper.secure.key";
        System.setProperty(secureKey, "shouldNotBeReturned");
        SecurityManager originalSm = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPermission(java.security.Permission perm) {
                    // allow everything else
                }

                @Override
                public void checkPropertyAccess(String prop) {
                    if (secureKey.equals(prop)) {
                        throw new SecurityException("Access denied for key: " + prop);
                    }
                }
            });

            assertNull("Should return null when a SecurityException is thrown",
                    OptionHelper.getSystemProperty(secureKey));
        } finally {
            // restore original security manager and clean up
            System.setSecurityManager(originalSm);
            System.clearProperty(secureKey);
        }
    }
}
