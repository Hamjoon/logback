package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_getSystemProperty_10_STest {

    @Test
    public void testGetSystemProperty() {
        final String key = "OptionHelperTestKey";
        final String expectedValue = "testValue";

        // Ensure the property is not set before the test
        System.clearProperty(key);
        try {
            // When the property is absent, the method should return null
            assertNull("Expected null for absent system property", OptionHelper.getSystemProperty(key));

            // Set the property and verify the method returns the correct value
            System.setProperty(key, expectedValue);
            assertEquals("Expected the value set in System properties to be returned",
                    expectedValue, OptionHelper.getSystemProperty(key));
        } finally {
            // Clean up the system property to avoid side‑effects on other tests
            System.clearProperty(key);
        }
    }
}
