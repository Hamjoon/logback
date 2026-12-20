package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_getSystemProperty_8_STest {

    @Test
    public void testGetSystemProperty() {
        String key = "optionhelper.test.key";
        String value = "someValue";
        String defaultVal = "defaultValue";

        // Ensure the property is not set and the default is returned
        System.clearProperty(key);
        assertEquals("When the property is absent, the default should be returned",
                defaultVal, OptionHelper.getSystemProperty(key, defaultVal));

        // Set the property and verify the actual value is returned
        System.setProperty(key, value);
        try {
            assertEquals("When the property is present, its value should be returned",
                    value, OptionHelper.getSystemProperty(key, defaultVal));
        } finally {
            // Clean up to avoid side‑effects for other tests
            System.clearProperty(key);
        }

        // Verify that a null key also yields the default value
        assertEquals("A null key should result in the default value",
                defaultVal, OptionHelper.getSystemProperty(null, defaultVal));
    }
}
