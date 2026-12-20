package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_getSystemProperty_10_STest {

    @Test
    public void testGetSystemProperty() {
        // Use a unique key to avoid interfering with other tests or the environment
        final String testKey = "OptionHelperTestKey";

        // Ensure the property is not set at the start of the test
        System.clearProperty(testKey);
        assertNull("Property should be null when not defined", OptionHelper.getSystemProperty(testKey));

        // Define the property and verify that the helper returns the correct value
        final String testValue = "someValue";
        System.setProperty(testKey, testValue);
        assertEquals("Helper should return the value of the defined system property",
                testValue, OptionHelper.getSystemProperty(testKey));

        // Remove the property again and verify that the helper now returns null
        System.clearProperty(testKey);
        assertNull("Property should be null after being cleared", OptionHelper.getSystemProperty(testKey));
    }

    @Test(expected = NullPointerException.class)
    public void testGetSystemProperty_NullKey_ThrowsNPE() {
        // The helper is expected to throw a NullPointerException when the key is null
        OptionHelper.getSystemProperty(null);
    }
}
