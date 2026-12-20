package ch.qos.logback.core.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Properties;

/**
 * Tests for {@link OptionHelper#getSystemProperties()}.
 */
public class OptionHelper_getSystemProperties_13_SDTest {

    @Test
    public void testGetSystemProperties() {
        // -----------------------------------------------------------------
        // 1. Normal operation – the method should return the real system
        //    properties and contain a well‑known key.
        // -----------------------------------------------------------------
        Properties sysProps = OptionHelper.getSystemProperties();
        assertNotNull("Returned properties must not be null", sysProps);
        // java.version is guaranteed to be present on any JVM
        assertThat("System properties should contain java.version",
                sysProps.stringPropertyNames(),
                Matchers.hasItem("java.version"));

        // -----------------------------------------------------------------
        // 2. SecurityException handling – install a SecurityManager that
        //    denies property access and verify that an empty Properties
        //    instance is returned instead of propagating the exception.
        // -----------------------------------------------------------------
        SecurityManager originalSm = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPropertiesAccess() {
                    throw new SecurityException("Access to system properties denied");
                }

                // Allow all other permission checks so the test does not fail
                @Override
                public void checkPermission(java.security.Permission perm) {
                    // no‑op
                }
            });

            Properties emptyProps = OptionHelper.getSystemProperties();
            assertNotNull("Returned properties must not be null even when access is denied", emptyProps);
            assertTrue("When a SecurityException occurs, an empty Properties object should be returned",
                    emptyProps.isEmpty());
        } finally {
            // Restore the original SecurityManager to avoid side effects on other tests
            System.setSecurityManager(originalSm);
        }
    }
}
