package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_getSystemProperty_8_STest {

    @Test
    public void testGetSystemProperty() {
        final String key = "OptionHelperTestKey";
        final String defaultValue = "default";

        // Ensure the property is not set and the default is returned
        System.clearProperty(key);
        assertEquals("When the system property is absent, the default should be returned",
                defaultValue, OptionHelper.getSystemProperty(key, defaultValue));

        // Set the property and verify the method returns the actual value
        final String actualValue = "actualValue";
        System.setProperty(key, actualValue);
        try {
            assertEquals("When the system property is present, its value should be returned",
                    actualValue, OptionHelper.getSystemProperty(key, defaultValue));
        } finally {
            // Clean up to avoid side‑effects for other tests
            System.clearProperty(key);
        }
    }
}
