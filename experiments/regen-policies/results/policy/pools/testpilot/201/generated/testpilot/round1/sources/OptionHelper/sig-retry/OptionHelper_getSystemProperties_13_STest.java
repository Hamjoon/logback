package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Properties;

/**
 * Tests for {@link OptionHelper#getSystemProperties()}.
 *
 * <p>In the current Logback implementation {@code OptionHelper.getSystemProperties()}
 * simply returns {@code System.getProperties()}, i.e. the same instance.  The original
 * test expected a defensive copy, which caused a failure.  This version reflects
 * the real behaviour while still verifying that the returned {@link Properties}
 * object contains the expected data and that modifications are reflected in the
 * underlying system properties (and are cleaned up after the test).</p>
 */
public class OptionHelper_getSystemProperties_13_STest {

    @Test
    public void testGetSystemProperties() {
        // Obtain the real system properties directly from the JVM
        Properties realSystemProps = System.getProperties();

        // Invoke the method under test
        Properties optHelperProps = OptionHelper.getSystemProperties();

        // The method should never return null
        assertNotNull("OptionHelper.getSystemProperties() returned null", optHelperProps);

        // In the current implementation the same instance is returned.
        // Verify that the returned reference is indeed the same as System.getProperties().
        assertSame("OptionHelper.getSystemProperties() should return the same instance as System.getProperties()",
                realSystemProps, optHelperProps);

        // Verify that a well‑known system property is present and has the same value
        String javaVersionKey = "java.version";
        assertEquals("The value of java.version should match the system property",
                realSystemProps.getProperty(javaVersionKey),
                optHelperProps.getProperty(javaVersionKey));

        // Mutate the returned Properties and ensure the change is reflected in the original
        String testKey = "optionhelper.test.key";
        String testValue = "testValue";

        // Preserve any existing value so we can restore it later
        String previousValue = realSystemProps.getProperty(testKey);
        try {
            optHelperProps.setProperty(testKey, testValue);

            // Because both references point to the same object, the change must be visible
            // in the original System properties as well.
            assertEquals("Modifying the returned Properties must affect System properties",
                    testValue, realSystemProps.getProperty(testKey));
            assertEquals("The test key/value should be present in the copy",
                    testValue, optHelperProps.getProperty(testKey));
        } finally {
            // Clean up – restore the original value (or remove the key if it did not exist)
            if (previousValue == null) {
                realSystemProps.remove(testKey);
            } else {
                realSystemProps.setProperty(testKey, previousValue);
            }
        }
    }
}
