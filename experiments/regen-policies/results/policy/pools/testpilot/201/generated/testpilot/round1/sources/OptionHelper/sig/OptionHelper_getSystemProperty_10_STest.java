package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_getSystemProperty_10_STest {

    @Test
    public void testGetSystemProperty() {
        final String key = "OptionHelperTestKey";
        final String expectedValue = "someValue";

        // Ensure the property is not set and the method returns null
        System.clearProperty(key);
        assertNull("Expected null when system property is not defined", OptionHelper.getSystemProperty(key));

        // Set the property and verify the method returns the correct value
        System.setProperty(key, expectedValue);
        assertEquals("Expected the value set in the system properties", expectedValue,
                OptionHelper.getSystemProperty(key));

        // Clean up
        System.clearProperty(key);
    }
}
