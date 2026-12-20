package ch.qos.logback.core;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getProperty_7_SDTest {

    @Test
    public void testGetProperty() {
        // Arrange: create a ContextBase and configure it
        ContextBase context = new ContextBase();
        context.setName("MyTestContext");
        context.putProperty("simpleKey", "simpleValue");
        context.putProperty("numericKey", "12345");

        // Act & Assert: normal property retrieval
        assertEquals("simpleValue", context.getProperty("simpleKey"));
        assertEquals("12345", context.getProperty("numericKey"));

        // Act & Assert: special key CONTEXT_NAME should return the context name
        assertEquals("MyTestContext", context.getProperty(CoreConstants.CONTEXT_NAME_KEY));

        // Act & Assert: unknown key should yield null
        assertNull(context.getProperty("nonExistentKey"));

        // Act & Assert: null key should also yield null (defensive check)
        assertNull(context.getProperty(null));
    }
}
