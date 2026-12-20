package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Properties;

/**
 * Test class for {@link OptionHelper#getSystemProperties()}.
 */
public class OptionHelper_getSystemProperties_13_STest {

    @Test
    public void testGetSystemProperties() {
        // Obtain the properties via the method under test
        Properties optProps = OptionHelper.getSystemProperties();

        // The returned object must not be null
        assertNotNull("OptionHelper.getSystemProperties() returned null", optProps);

        // It must be a different instance than System.getProperties()
        assertNotSame("Returned Properties should be a copy, not the original System properties",
                System.getProperties(), optProps);

        // It should contain a well‑known system property (e.g., java.version)
        String expectedJavaVersion = System.getProperty("java.version");
        assertEquals("The java.version property should be present and equal to the system value",
                expectedJavaVersion, optProps.getProperty("java.version"));

        // Modifying the returned Properties must not affect the real system properties
        String testKey = "optionHelper.test.key";
        String originalSystemValue = System.getProperty(testKey); // likely null
        optProps.setProperty(testKey, "testValue");
        assertEquals("Changing the copy must not change the actual system property",
                originalSystemValue, System.getProperty(testKey));
    }
}
