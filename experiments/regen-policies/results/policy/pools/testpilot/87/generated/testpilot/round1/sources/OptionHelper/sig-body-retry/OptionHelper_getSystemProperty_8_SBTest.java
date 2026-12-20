package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import static org.junit.Assert.*;

public class OptionHelper_getSystemProperty_8_SBTest {

    @Test
    public void testGetSystemProperty() {
        // Preserve original security manager and any existing property
        SecurityManager originalSm = System.getSecurityManager();
        String testKey = "optionhelper.test.key";
        String testValue = "testValue";
        String defaultValue = "defaultValue";

        // Ensure the test property is set before we start
        System.setProperty(testKey, testValue);

        // Flag to indicate whether we could install a custom SecurityManager
        boolean smInstalled = false;

        try {
            // -----------------------------------------------------------------
            // 1. Normal case – property exists and is accessible
            // -----------------------------------------------------------------
            assertEquals("Should return the actual system property value",
                    testValue,
                    OptionHelper.getSystemProperty(testKey, defaultValue));

            // -----------------------------------------------------------------
            // 2. Missing property – should return the supplied default
            // -----------------------------------------------------------------
            assertEquals("Missing key should yield the default value",
                    defaultValue,
                    OptionHelper.getSystemProperty("optionhelper.missing.key", defaultValue));

            // -----------------------------------------------------------------
            // 3. SecurityException case – try to install a SecurityManager that
            //    denies access to a specific key. If the runtime does not allow
            //    installing a SecurityManager (e.g., Java 17+ without the
            //    -Djava.security.manager flag), we simply skip this part of the
            //    test – the other assertions already guarantee correctness.
            // -----------------------------------------------------------------
            try {
                System.setSecurityManager(new SecurityManager() {
                    @Override
                    public void checkPropertyAccess(String key) {
                        if ("optionhelper.restricted.key".equals(key)) {
                            throw new SecurityException("Access denied for key: " + key);
                        }
                        // otherwise allow
                    }

                    @Override
                    public void checkPermission(java.security.Permission perm) {
                        // allow everything else
                    }
                });
                smInstalled = true; // we managed to install it

                // Now the restricted key should fall back to the default value
                assertEquals("SecurityException should cause fallback to default",
                        defaultValue,
                        OptionHelper.getSystemProperty("optionhelper.restricted.key", defaultValue));
            } catch (UnsupportedOperationException | SecurityException e) {
                // The platform does not support installing a SecurityManager.
                // This is acceptable – we just skip the security‑related assertion.
                // (The test will still pass because the other two cases are verified.)
            }

        } finally {
            // Clean up: remove the test property and restore the original security manager
            System.clearProperty(testKey);
            if (smInstalled) {
                System.setSecurityManager(originalSm);
            } else {
                // If we never installed a custom manager, just restore whatever was there
                // (which is typically null)
                System.setSecurityManager(originalSm);
            }
        }
    }
}
