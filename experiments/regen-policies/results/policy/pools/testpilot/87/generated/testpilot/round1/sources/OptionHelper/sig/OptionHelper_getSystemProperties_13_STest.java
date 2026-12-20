package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import java.util.Properties;
import static org.junit.Assert.*;

public class OptionHelper_getSystemProperties_13_STest {

    @Test
    public void testGetSystemProperties() {
        // Arrange: add a temporary system property
        final String testKey = "optionHelper.test.key";
        final String testValue = "testValue";
        final String originalValue = System.getProperty(testKey);
        System.setProperty(testKey, testValue);

        try {
            // Act: retrieve the properties via OptionHelper
            Properties sysProps = OptionHelper.getSystemProperties();

            // Assert: the returned object is not null
            assertNotNull("Returned properties should not be null", sysProps);

            // Assert: it contains the test property with the correct value
            assertEquals("Returned properties should contain the test key/value",
                    testValue, sysProps.getProperty(testKey));

            // Assert: the returned Properties instance is a copy, not the original
            assertNotSame("Returned Properties should be a copy, not the original System properties",
                    System.getProperties(), sysProps);

            // Modify the returned Properties and ensure System properties stay unchanged
            sysProps.setProperty(testKey, "modifiedValue");
            assertEquals("Modifying the returned Properties must not affect System properties",
                    testValue, System.getProperty(testKey));
        } finally {
            // Clean up: restore original system property state
            if (originalValue != null) {
                System.setProperty(testKey, originalValue);
            } else {
                System.clearProperty(testKey);
            }
        }
    }
}
