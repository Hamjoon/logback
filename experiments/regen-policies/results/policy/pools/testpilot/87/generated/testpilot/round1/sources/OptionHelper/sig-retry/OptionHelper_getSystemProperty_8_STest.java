package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_getSystemProperty_8_STest {

    @Test
    public void testGetSystemPropertyAbsentAndPresent() {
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
    }

    @Test(expected = NullPointerException.class)
    public void testGetSystemPropertyNullKeyThrowsException() {
        // OptionHelper is expected to throw a NullPointerException when the key is null
        OptionHelper.getSystemProperty(null, "defaultValue");
    }
}
