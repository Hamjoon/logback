package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getProperty_6_STest {

    @Test
    public void testGetProperty() {
        // Arrange
        ContextBase context = new ContextBase();

        // Act & Assert: property not present should return null
        assertNull("Missing key should return null", context.getProperty("missingKey"));

        // Set a property and verify retrieval
        context.putProperty("testKey", "initialValue");
        assertEquals("Should return the value that was put", "initialValue", context.getProperty("testKey"));

        // Override the same property and verify the new value is returned
        context.putProperty("testKey", "overriddenValue");
        assertEquals("Should return the overridden value", "overriddenValue", context.getProperty("testKey"));

        // Verify that an empty string key works as expected
        context.putProperty("", "emptyKeyValue");
        assertEquals("Empty string key should be handled", "emptyKeyValue", context.getProperty(""));
    }
}
