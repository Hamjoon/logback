package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.junit.Assume;

import java.security.Permission;
import java.util.Properties;

import static org.junit.Assert.*;

public class OptionHelper_getSystemProperties_13_SBDTest {

    @Test
    public void testGetSystemProperties() {
        // Normal case – no security manager, should return the same Properties instance
        Properties sysProps = System.getProperties();
        Properties result = OptionHelper.getSystemProperties();
        assertSame("OptionHelper should return the system properties instance when accessible", sysProps, result);

        // Security‑restricted case – try to install a SecurityManager that denies property access.
        // In recent JDKs (>= 19) setting a SecurityManager throws UnsupportedOperationException
        // because the feature is deprecated. If that happens we simply skip this part of the test.
        SecurityManager original = System.getSecurityManager();
        SecurityManager restrictiveSM = new SecurityManager() {
            @Override
            public void checkPropertiesAccess() {
                throw new SecurityException("Access to system properties denied");
            }

            // Allow all other permission checks so the test environment stays functional
            @Override
            public void checkPermission(Permission perm) {
                // no‑op
            }
        };

        boolean securityManagerInstalled = false;
        try {
            System.setSecurityManager(restrictiveSM);
            securityManagerInstalled = true;
        } catch (UnsupportedOperationException e) {
            // SecurityManager cannot be installed on this JDK – skip the restricted test part.
            Assume.assumeTrue("SecurityManager not supported on this JDK, skipping restricted test", false);
        }

        if (securityManagerInstalled) {
            try {
                Properties restrictedResult = OptionHelper.getSystemProperties();
                assertNotNull("OptionHelper must never return null", restrictedResult);
                assertTrue("When a SecurityException occurs, OptionHelper should return an empty Properties",
                        restrictedResult.isEmpty());
            } finally {
                // Restore the original security manager to avoid side effects on other tests
                System.setSecurityManager(original);
            }
        }
    }
}
