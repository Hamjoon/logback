package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class OptionHelper_getSystemProperty_10_SBTest {

    @Test
    public void testGetSystemProperty() {
        final String testKey = "optionhelper.test.key";

        // -----------------------------------------------------------------
        // 1. Normal case – property is present
        // -----------------------------------------------------------------
        String originalValue = System.getProperty(testKey);
        try {
            System.setProperty(testKey, "expectedValue");
            String result = OptionHelper.getSystemProperty(testKey);
            assertThat("Should return the value set in System properties", result, is("expectedValue"));
        } finally {
            // restore original value (or clear if it was not set)
            if (originalValue != null) {
                System.setProperty(testKey, originalValue);
            } else {
                System.clearProperty(testKey);
            }
        }

        // -----------------------------------------------------------------
        // 2. Property not defined – should return null
        // -----------------------------------------------------------------
        System.clearProperty(testKey);
        assertNull("Undefined property must yield null", OptionHelper.getSystemProperty(testKey));

        // -----------------------------------------------------------------
        // 3. SecurityException path – a SecurityManager that forbids property access
        // -----------------------------------------------------------------
        SecurityManager originalSm = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPropertyAccess(String key) {
                    // Throw a SecurityException for any property access
                    throw new SecurityException("Access denied for key: " + key);
                }

                @Override
                public void checkPermission(java.security.Permission perm) {
                    // Allow everything else
                }
            });

            // Even though the property exists, the SecurityManager will block it
            System.setProperty(testKey, "valueShouldBeHidden");
            String securedResult = OptionHelper.getSystemProperty(testKey);
            assertNull("When a SecurityException occurs, getSystemProperty must return null", securedResult);
        } finally {
            // Restore the original SecurityManager and clean up the test property
            System.setSecurityManager(originalSm);
            System.clearProperty(testKey);
        }
    }
}
