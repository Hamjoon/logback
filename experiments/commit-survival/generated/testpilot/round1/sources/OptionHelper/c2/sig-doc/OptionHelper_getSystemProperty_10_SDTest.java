package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class OptionHelper_getSystemProperty_10_SDTest {

    @Test
    public void testGetSystemProperty() {
        final String key = "optionhelper.test.key";

        // 1. Normal case – property present
        System.setProperty(key, "expectedValue");
        try {
            String result = OptionHelper.getSystemProperty(key);
            assertThat("Should return the value of the existing system property", result, is("expectedValue"));
        } finally {
            System.clearProperty(key);
        }

        // 2. Property absent – should return null
        String absentResult = OptionHelper.getSystemProperty(key);
        assertThat("Missing property should yield null", absentResult, nullValue());

        // 3. SecurityException is absorbed – should also return null
        SecurityManager originalSm = System.getSecurityManager();
        SecurityManager denyingSm = new SecurityManager() {
            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything else
            }

            @Override
            public void checkPropertyAccess(String prop) {
                if (key.equals(prop)) {
                    throw new SecurityException("Access denied for key: " + prop);
                }
            }
        };

        try {
            System.setSecurityManager(denyingSm);
            // Even though the property is not set, the call will trigger a SecurityException
            // which OptionHelper must swallow and return null.
            String secResult = OptionHelper.getSystemProperty(key);
            assertThat("SecurityException should be swallowed and result be null", secResult, nullValue());
        } finally {
            // Restore original security manager to avoid side‑effects on other tests
            System.setSecurityManager(originalSm);
        }
    }
}
