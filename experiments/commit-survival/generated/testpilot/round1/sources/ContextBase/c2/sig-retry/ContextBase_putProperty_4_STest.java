package ch.qos.logback.core;

import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_putProperty_4_STest {

    @Test
    public void testPutProperty() {
        // Arrange: create a ContextBase
        ContextBase context = new ContextBase();

        // Act: put a property
        context.putProperty("testKey", "testValue");

        // Assert: property is stored
        assertEquals("testValue", context.getProperty("testKey"));

        // Act: remove the property by passing null as the value
        context.putProperty("testKey", null);

        // Assert: property is no longer present
        assertNull(context.getProperty("testKey"));
    }
}
