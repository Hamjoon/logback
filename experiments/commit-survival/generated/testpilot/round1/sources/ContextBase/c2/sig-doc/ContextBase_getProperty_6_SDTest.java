package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getProperty_6_SDTest {

    @Test
    public void testGetProperty() {
        // Arrange: create a context, give it a name and a custom property
        ContextBase context = new ContextBase();
        context.setName("myContext");
        context.putProperty("customKey", "customValue");

        // Act & Assert: normal property retrieval
        assertEquals("customValue", context.getProperty("customKey"));

        // Act & Assert: special key CONTEXT_NAME should return the context name
        assertEquals("myContext", context.getProperty(CoreConstants.CONTEXT_NAME_KEY));

        // Act & Assert: unknown key should return null (no exception)
        assertNull(context.getProperty("nonExistentKey"));
    }
}
