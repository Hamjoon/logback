package ch.qos.logback.core;

import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_putProperty_4_STest {

    @Test
    public void testPutProperty() {
        // Arrange: create a ContextBase
        ContextBase context = new ContextBase();

        // Act: put a property into the context
        context.putProperty("myKey", "myValue");

        // Assert: the property is stored and retrievable
        assertEquals("myValue", context.getProperty("myKey"));
    }
}
