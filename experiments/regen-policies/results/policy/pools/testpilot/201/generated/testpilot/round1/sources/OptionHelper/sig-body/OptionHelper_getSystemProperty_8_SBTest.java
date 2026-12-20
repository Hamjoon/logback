package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_getSystemProperty_8_SBTest {

    @Test
    public void testGetSystemProperty() {
        // ----- Normal case: property is present -----
        String presentKey = "optionhelper.test.key";
        String presentValue = "someValue";
        System.setProperty(presentKey, presentValue);
        assertEquals(presentValue, OptionHelper.getSystemProperty(presentKey, "default"));

        // ----- Default case: property is absent -----
        String missingKey = "optionhelper.missing.key";
        String defaultMissing = "defaultMissing";
        assertEquals(defaultMissing, OptionHelper.getSystemProperty(missingKey, defaultMissing));

        // ----- SecurityException case: access denied by SecurityManager -----
        final String restrictedKey = "optionhelper.restricted.key";
        final String defaultRestricted = "restrictedDefault";

        // Ensure the property would be visible if not for the security restriction
        System.setProperty(restrictedKey, "shouldNotBeReturned");

        SecurityManager original = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPermission(java.security.Permission perm) {
                    // allow all other permissions
                }

                @Override
                public void checkPropertyAccess(String key) {
                    if (restrictedKey.equals(key)) {
                        throw new SecurityException("Access denied for key: " + key);
                    }
                }
            });

            // The method should catch the SecurityException and return the default value
            assertEquals(defaultRestricted, OptionHelper.getSystemProperty(restrictedKey, defaultRestricted));
        } finally {
            // Restore the original security manager to avoid side‑effects on other tests
            System.setSecurityManager(original);
        }

        // Cleanup
        System.clearProperty(presentKey);
        System.clearProperty(restrictedKey);
    }
}
