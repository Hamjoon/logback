package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Properties;

/**
 * Tests for {@link OptionHelper#getSystemProperties()}.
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

        // It should return a different instance (a copy) – modifications must not affect the original
        assertNotSame("Returned Properties should be a copy, not the original instance",
                realSystemProps, optHelperProps);

        // Verify that a well‑known system property is present and has the same value
        String javaVersionKey = "java.version";
        assertEquals("The value of java.version should match the system property",
                realSystemProps.getProperty(javaVersionKey),
                optHelperProps.getProperty(javaVersionKey));

        // Mutate the returned Properties and ensure the real system properties stay unchanged
        String testKey = "optionhelper.test.key";
        String testValue = "testValue";
        optHelperProps.setProperty(testKey, testValue);
        assertNull("Modifying the copy must not affect the original System properties",
                realSystemProps.getProperty(testKey));
        // Also verify that the change is reflected in the copy itself
        assertEquals("The test key/value should be present in the copy",
                testValue, optHelperProps.getProperty(testKey));
    }
}
