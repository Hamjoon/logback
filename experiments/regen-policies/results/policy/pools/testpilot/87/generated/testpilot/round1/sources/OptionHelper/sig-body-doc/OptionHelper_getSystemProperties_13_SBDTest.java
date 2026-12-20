package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import java.util.Properties;
import java.security.Permission;

import static org.junit.Assert.*;

public class OptionHelper_getSystemProperties_13_SBDTest {

    @Test
    public void testGetSystemProperties() {
        // Normal case – no security manager, should return the same Properties instance
        Properties sysProps = System.getProperties();
        Properties result = OptionHelper.getSystemProperties();
        assertSame("OptionHelper should return the system properties instance when accessible", sysProps, result);

        // Security‑restricted case – install a SecurityManager that denies property access
        SecurityManager original = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPropertiesAccess() {
                    throw new SecurityException("Access to system properties denied");
                }

                // Allow all other permission checks so the test environment stays functional
                @Override
                public void checkPermission(Permission perm) {
                    // no‑op
                }
            });

            Properties restrictedResult = OptionHelper.getSystemProperties();
            assertNotNull("OptionHelper must never return null", restrictedResult);
            assertTrue("When a SecurityException occurs, OptionHelper should return an empty Properties", restrictedResult.isEmpty());
        } finally {
            // Restore the original security manager to avoid side effects on other tests
            System.setSecurityManager(original);
        }
    }
}
