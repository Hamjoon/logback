package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_getSystemProperty_8_STest {

    @Test
    public void testGetSystemProperty() {
        final String key = "OptionHelperTestKey";

        // Ensure the property is not set before the test
        System.clearProperty(key);

        // 1. When the property is absent, the default value should be returned
        String defaultWhenMissing = "defaultMissing";
        assertEquals("Should return the supplied default when property is not set",
                defaultWhenMissing,
                OptionHelper.getSystemProperty(key, defaultWhenMissing));

        // 2. Set a system property and verify that the method returns its value,
        //    ignoring the default argument
        String expectedValue = "actualValue";
        System.setProperty(key, expectedValue);
        try {
            String defaultWhenPresent = "defaultPresent";
            assertEquals("Should return the system property value when it is set",
                    expectedValue,
                    OptionHelper.getSystemProperty(key, defaultWhenPresent));
        } finally {
            // Clean up to avoid side‑effects on other tests
            System.clearProperty(key);
        }

        // 3. Verify that a null default is handled correctly (i.e., returns null
        //    when the property is not defined)
        assertNull("When property is missing and default is null, result should be null",
                OptionHelper.getSystemProperty(key, null));
    }
}
