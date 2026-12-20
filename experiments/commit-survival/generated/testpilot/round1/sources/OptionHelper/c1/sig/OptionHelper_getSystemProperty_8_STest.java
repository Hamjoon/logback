package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_getSystemProperty_8_STest {

    @Test
    public void testGetSystemProperty() {
        final String key = "optionhelper.test.key";
        final String defaultValue = "defaultValue";
        final String propertyValue = "testValue";

        // Ensure the property is not set before the test
        System.clearProperty(key);
        // When the property is absent, the default should be returned
        assertEquals("When the system property is missing, the default value must be returned",
                defaultValue, OptionHelper.getSystemProperty(key, defaultValue));

        // Set the system property and verify that the method returns the actual value
        System.setProperty(key, propertyValue);
        assertEquals("When the system property is present, its value must be returned",
                propertyValue, OptionHelper.getSystemProperty(key, defaultValue));

        // Clean up after the test
        System.clearProperty(key);
    }
}
