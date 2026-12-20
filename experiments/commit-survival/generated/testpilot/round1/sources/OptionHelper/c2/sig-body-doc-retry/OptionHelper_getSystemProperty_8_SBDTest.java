package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_getSystemProperty_8_SBDTest {

    @Test
    public void testGetSystemProperty() {
        final String key = "optionhelper.test.key";

        // Preserve any existing value so we can restore it later
        final String original = System.getProperty(key);

        try {
            // -----------------------------------------------------------------
            // 1. Normal case – property is present
            // -----------------------------------------------------------------
            System.setProperty(key, "presentValue");
            String result = OptionHelper.getSystemProperty(key, "defaultValue");
            assertEquals("presentValue", result);

            // -----------------------------------------------------------------
            // 2. Property absent – default should be returned
            // -----------------------------------------------------------------
            System.clearProperty(key);
            result = OptionHelper.getSystemProperty(key, "defaultWhenMissing");
            assertEquals("defaultWhenMissing", result);

            // -----------------------------------------------------------------
            // 3. SecurityException case – default should be returned
            // -----------------------------------------------------------------
            // Install a SecurityManager that throws SecurityException for any
            // attempt to read the specific system property.
            SecurityManager originalSm = System.getSecurityManager();
            System.setSecurityManager(new SecurityManager() {
                // This method is called by the JDK when a property is accessed.
                public void checkPropertyAccess(String prop) {
                    if (key.equals(prop)) {
                        throw new SecurityException("Access denied for testing");
                    }
                }

                // The other checks are delegated to the default implementation.
                public void checkPermission(java.security.Permission perm) {
                    // allow everything else
                }
            });

            try {
                // Even though we set a value, the custom SecurityManager will block it.
                System.setProperty(key, "shouldNotBeSeen");
                result = OptionHelper.getSystemProperty(key, "defaultOnSec");
                assertEquals("defaultOnSec", result);
            } finally {
                // Restore the original SecurityManager
                System.setSecurityManager(originalSm);
            }

        } finally {
            // Restore the original system property (or clear it if it was absent)
            if (original != null) {
                System.setProperty(key, original);
            } else {
                System.clearProperty(key);
            }
        }
    }
}
