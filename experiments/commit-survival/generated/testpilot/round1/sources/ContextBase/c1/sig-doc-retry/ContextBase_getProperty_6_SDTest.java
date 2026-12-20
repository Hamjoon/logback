package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getProperty_6_SDTest {

    @Test
    public void testGetProperty() {
        // Arrange: create a context and configure it
        ContextBase context = new ContextBase();
        context.setName("myContext");
        context.putProperty("myKey", "myValue");

        // Act & Assert: normal property retrieval
        assertEquals("myValue", context.getProperty("myKey"));

        // Act & Assert: special key CONTEXT_NAME_KEY should return the context name
        assertEquals("myContext", context.getProperty(CoreConstants.CONTEXT_NAME_KEY));

        // Act & Assert: unknown key should return null (no exception)
        assertNull(context.getProperty("nonExistentKey"));
    }
}
