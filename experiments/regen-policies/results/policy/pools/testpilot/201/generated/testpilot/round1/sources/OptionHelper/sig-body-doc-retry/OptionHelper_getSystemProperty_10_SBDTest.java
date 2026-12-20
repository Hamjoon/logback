package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Assume;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class OptionHelper_getSystemProperty_10_SBDTest {

    @Test
    public void testGetSystemProperty() {
        // Preserve the original security manager so we can restore it later
        SecurityManager originalSm = System.getSecurityManager();

        // Define a key that will be allowed and one that will be denied
        final String allowedKey = "test.allowed.key";
        final String deniedKey = "test.denied.key";

        // Set a system property for the allowed key
        System.setProperty(allowedKey, "allowedValue");

        // Install a custom SecurityManager that throws SecurityException for the denied key
        SecurityManager restrictiveSm = new SecurityManager() {
            @Override
            public void checkPropertyAccess(String key) {
                if (deniedKey.equals(key)) {
                    throw new SecurityException("Access denied for key: " + key);
                }
                // otherwise allow
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything else
            }
        };

        boolean securityManagerInstalled = false;
        try {
            // Some JDK versions (e.g., JDK 17+) reject setting a SecurityManager.
            // If that happens, we simply skip the part of the test that requires it.
            System.setSecurityManager(restrictiveSm);
            securityManagerInstalled = true;
        } catch (UnsupportedOperationException | SecurityException ignored) {
            // SecurityManager cannot be installed – skip the denied‑key scenario.
        }

        try {
            // 1. Normal case – property is accessible
            String allowedResult = OptionHelper.getSystemProperty(allowedKey);
            assertThat("The allowed property should be returned unchanged",
                    allowedResult, is("allowedValue"));

            // 2. SecurityException case – property access is blocked
            // Only run this assertion if we successfully installed the restrictive SecurityManager.
            Assume.assumeTrue("SecurityManager not installed – skipping denied‑key test", securityManagerInstalled);
            String deniedResult = OptionHelper.getSystemProperty(deniedKey);
            assertThat("When a SecurityException occurs, getSystemProperty should return null",
                    deniedResult, nullValue());

        } finally {
            // Restore the original security manager regardless of test outcome
            if (securityManagerInstalled) {
                System.setSecurityManager(originalSm);
            }
            // Clean up the test property
            System.clearProperty(allowedKey);
        }
    }
}
