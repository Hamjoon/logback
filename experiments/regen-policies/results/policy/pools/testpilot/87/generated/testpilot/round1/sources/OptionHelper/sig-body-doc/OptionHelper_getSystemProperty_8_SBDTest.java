package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_getSystemProperty_8_SBDTest {

    @Test
    public void testGetSystemProperty() {
        // ----- normal case: property present -----
        String presentKey = "test.present.key";
        String presentValue = "presentValue";
        System.setProperty(presentKey, presentValue);
        assertEquals(presentValue, OptionHelper.getSystemProperty(presentKey, "default"));

        // ----- normal case: property absent -----
        String absentKey = "test.absent.key";
        String defaultForAbsent = "defaultAbsent";
        System.clearProperty(absentKey); // ensure it is not set
        assertEquals(defaultForAbsent, OptionHelper.getSystemProperty(absentKey, defaultForAbsent));

        // ----- security exception case -----
        final String restrictedKey = "test.restricted.key";
        final String defaultForRestricted = "defaultRestricted";
        System.setProperty(restrictedKey, "shouldNotBeSeen");

        SecurityManager originalSm = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPermission(java.security.Permission perm) {
                    // allow everything else
                }

                @Override
                public void checkPropertyAccess(String key) {
                    if (restrictedKey.equals(key)) {
                        throw new SecurityException("Access to property '" + key + "' is denied");
                    }
                    // otherwise allow
                }
            });

            // The call must swallow the SecurityException and return the default value
            assertEquals(defaultForRestricted,
                    OptionHelper.getSystemProperty(restrictedKey, defaultForRestricted));
        } finally {
            // Restore the original security manager to avoid side‑effects on other tests
            System.setSecurityManager(originalSm);
        }

        // Cleanup
        System.clearProperty(presentKey);
        System.clearProperty(restrictedKey);
    }
}
