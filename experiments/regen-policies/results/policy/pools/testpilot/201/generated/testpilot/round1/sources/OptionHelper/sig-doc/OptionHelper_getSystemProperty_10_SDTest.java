package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.Permission;

public class OptionHelper_getSystemProperty_10_SDTest {

    @Test
    public void testGetSystemProperty() {
        final String key = "optionHelper.test.key";
        final String value = "testValue";

        // set a known system property
        System.setProperty(key, value);
        try {
            // normal case – property should be returned
            String normalResult = OptionHelper.getSystemProperty(key);
            assertEquals("Property should be retrieved when accessible", value, normalResult);

            // install a SecurityManager that blocks access to this key
            SecurityManager originalSm = System.getSecurityManager();
            SecurityManager blockingSm = new SecurityManager() {
                @Override
                public void checkPermission(Permission perm) {
                    // allow everything else
                }

                @Override
                public void checkPropertyAccess(String k) {
                    if (key.equals(k)) {
                        throw new SecurityException("Access to property '" + k + "' is denied");
                    }
                }
            };
            System.setSecurityManager(blockingSm);
            try {
                // when a SecurityException is thrown, OptionHelper should return null
                String blockedResult = OptionHelper.getSystemProperty(key);
                assertNull("When a SecurityException occurs, the method should return null", blockedResult);
            } finally {
                // restore the original SecurityManager
                System.setSecurityManager(originalSm);
            }
        } finally {
            // clean up the system property
            System.clearProperty(key);
        }
    }
}
