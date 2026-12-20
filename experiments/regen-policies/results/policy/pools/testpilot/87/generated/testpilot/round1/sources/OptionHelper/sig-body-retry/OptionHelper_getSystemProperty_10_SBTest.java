package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.junit.Assume;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class OptionHelper_getSystemProperty_10_SBTest {

    @Test
    public void testGetSystemProperty() {
        // Preserve original state
        SecurityManager originalSm = System.getSecurityManager();
        String testKey = "optionhelper.test.key";
        String testValue = "optionhelperTestValue";

        try {
            // 1. Normal case – property present
            System.setProperty(testKey, testValue);
            assertEquals("Should return the value of an existing system property",
                    testValue, OptionHelper.getSystemProperty(testKey));

            // 2. Property absent – should return null
            System.clearProperty(testKey);
            assertNull("Should return null when the property is not defined",
                    OptionHelper.getSystemProperty(testKey));

            // 3. SecurityException case – install a SecurityManager that forbids property access
            // Some JDK versions (e.g., JDK 17+) may reject setting a SecurityManager at runtime.
            // If that happens we simply skip this part of the test.
            try {
                System.setSecurityManager(new SecurityManager() {
                    @Override
                    public void checkPropertyAccess(String key) {
                        // Throw SecurityException for any property access
                        throw new SecurityException("Access denied for property: " + key);
                    }

                    // Required to avoid NPE in newer JDKs
                    @Override
                    public void checkPermission(java.security.Permission perm) {
                        // allow everything else
                    }
                });
            } catch (UnsupportedOperationException e) {
                // SecurityManager cannot be installed – skip the SecurityException branch
                Assume.assumeTrue("SecurityManager not supported on this JVM, skipping SecurityException test", false);
            }

            // When a SecurityException is thrown, OptionHelper should swallow it and return null
            assertNull("Should return null when a SecurityException occurs",
                    OptionHelper.getSystemProperty("any.key"));
        } finally {
            // Restore original SecurityManager and clean up the test property
            System.setSecurityManager(originalSm);
            System.clearProperty(testKey);
        }
    }
}
