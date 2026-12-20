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

        // Ensure that modifications to the returned Properties ARE reflected in the actual
        // system properties (OptionHelper returns the live System properties object)
        String testKey = "optionhelper.test.key";
        String originalSystemValue = System.getProperty(testKey);
        String temporaryValue = "temporaryValue";

        // Modify the returned Properties
        props.setProperty(testKey, temporaryValue);

        // The system property should now reflect the change
        assertEquals("System property should reflect changes made to the returned Properties",
                temporaryValue, System.getProperty(testKey));

        // Clean up: restore the original system property (if any) and keep the returned
        // Properties consistent with the system state
        if (originalSystemValue != null) {
            System.setProperty(testKey, originalSystemValue);
            props.setProperty(testKey, originalSystemValue);
        } else {
            System.clearProperty(testKey);
            props.remove(testKey);
        }
    }
}
