package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.Permission;

public class OptionHelper_getSystemProperty_10_SDTest {

    @Test
    public void testGetSystemProperty() {
        // ----- Normal property retrieval -----
        String normalKey = "optionhelper.test.key";
        String normalValue = "testValue";
        System.setProperty(normalKey, normalValue);
        try {
            assertEquals("Should return the value set in the system properties",
                    normalValue, OptionHelper.getSystemProperty(normalKey));
        } finally {
            System.clearProperty(normalKey);
        }

        // property not present -> should return null
        assertNull("Missing property must yield null", OptionHelper.getSystemProperty(normalKey));

        // ----- SecurityException handling -----
        final String secureKey = "optionhelper.secure.key";
        System.setProperty(secureKey, "shouldNotBeReturned");
        SecurityManager originalSm = System.getSecurityManager();
        try {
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

            // OptionHelper must absorb the SecurityException and return null
            assertNull("SecurityException must be absorbed and result in null",
                    OptionHelper.getSystemProperty(secureKey));
        } finally {
            // Restore original security manager and clean up
            System.setSecurityManager(originalSm);
            System.clearProperty(secureKey);
        }
    }
}
