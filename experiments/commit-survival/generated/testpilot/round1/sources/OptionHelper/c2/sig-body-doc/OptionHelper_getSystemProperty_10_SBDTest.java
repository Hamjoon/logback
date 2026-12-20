package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class OptionHelper_getSystemProperty_10_SBDTest {

    @Test
    public void testGetSystemProperty() {
        // -----------------------------------------------------------------
        // 1. Normal case – the property exists and is readable.
        // -----------------------------------------------------------------
        final String key = "optionhelper.test.key";
        final String value = "optionhelper-test-value";

        // make sure the property is set for the duration of the test
        String oldValue = System.setProperty(key, value);
        try {
            assertEquals("The property should be returned unchanged",
                    value,
                    OptionHelper.getSystemProperty(key));
        } finally {
            // restore previous value (or clear if it was not set)
            if (oldValue == null) {
                System.clearProperty(key);
            } else {
                System.setProperty(key, oldValue);
            }
        }

        // -----------------------------------------------------------------
        // 2. SecurityException case – a SecurityManager blocks access.
        // -----------------------------------------------------------------
        final SecurityManager originalSm = System.getSecurityManager();
        // a SecurityManager that throws SecurityException for any property access
        SecurityManager blockingSm = new SecurityManager() {
            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything else
            }

            @Override
            public void checkPropertyAccess(String key) {
                throw new SecurityException("Access to system property '" + key + "' is denied");
            }
        };

        try {
            System.setSecurityManager(blockingSm);
            // The key does not need to exist; the SecurityManager will block the call.
            String result = OptionHelper.getSystemProperty("any.restricted.key");
            assertNull("When a SecurityException is thrown, getSystemProperty must return null", result);
        } finally {
            // Restore the original SecurityManager to avoid side‑effects for other tests
            System.setSecurityManager(originalSm);
        }
    }
}
