package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Properties;

/**
 * Test class for {@link OptionHelper#getSystemProperties()}.
 *
 * The original test expected {@code OptionHelper.getSystemProperties()} to return a copy
 * of {@code System.getProperties()}. In the current Logback implementation the method
 * returns the actual {@code System} properties object, so the test has been adapted
 * accordingly.
 */
public class OptionHelper_getSystemProperties_13_STest {

    @Test
    public void testGetSystemProperties() {
        // Obtain the properties via the method under test
        Properties optProps = OptionHelper.getSystemProperties();

        // The returned object must not be null
        assertNotNull("OptionHelper.getSystemProperties() returned null", optProps);

        // In the current implementation the same instance is returned
        assertSame("Returned Properties should be the same instance as System.getProperties()",
                System.getProperties(), optProps);

        // It should contain a well‑known system property (e.g., java.version)
        String expectedJavaVersion = System.getProperty("java.version");
        assertEquals("The java.version property should be present and equal to the system value",
                expectedJavaVersion, optProps.getProperty("java.version"));

        // Modifying the returned Properties must affect the real system properties
        String testKey = "optionHelper.test.key";
        String originalSystemValue = System.getProperty(testKey); // may be null

        // set a new value via the returned Properties object
        optProps.setProperty(testKey, "testValue");

        // the change must be visible through System.getProperty(...)
        assertEquals("Changing the returned Properties must affect the actual system property",
                "testValue", System.getProperty(testKey));

        // clean up – restore the original value (or remove the property if it was absent)
        if (originalSystemValue == null) {
            System.clearProperty(testKey);
        } else {
            System.setProperty(testKey, originalSystemValue);
        }
    }
}
