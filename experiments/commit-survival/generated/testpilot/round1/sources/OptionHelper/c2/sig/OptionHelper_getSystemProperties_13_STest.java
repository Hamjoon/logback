package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import java.util.Properties;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_getSystemProperties_13_STest {

    @Test
    public void testGetSystemProperties() {
        // Retrieve the properties via the method under test
        Properties props = OptionHelper.getSystemProperties();

        // Basic sanity checks
        assertNotNull("Returned Properties should not be null", props);
        assertFalse("Returned Properties should not be empty", props.isEmpty());

        // Verify that a well‑known system property is present and matches the JVM value
        String expectedJavaVersion = System.getProperty("java.version");
        assertEquals("java.version property should match System.getProperty",
                expectedJavaVersion, props.getProperty("java.version"));

        // Ensure that modifications to the returned Properties do NOT affect the actual system properties
        // (OptionHelper is expected to return a copy, not the live System properties object)
        String testKey = "optionhelper.test.key";
        String originalValue = props.getProperty(testKey);
        props.setProperty(testKey, "temporaryValue");

        // The system property should remain unchanged (or absent)
        assertNull("System property should not be affected by changes to the returned Properties",
                System.getProperty(testKey));

        // Clean up the test key from the returned Properties to avoid side effects on other tests
        if (originalValue != null) {
            props.setProperty(testKey, originalValue);
        } else {
            props.remove(testKey);
        }
    }
}
