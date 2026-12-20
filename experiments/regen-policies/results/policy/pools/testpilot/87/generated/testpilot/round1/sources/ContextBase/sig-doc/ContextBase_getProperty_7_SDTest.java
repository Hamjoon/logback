package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getProperty_7_SDTest {

    @Test
    public void testGetProperty() {
        // Arrange: create a ContextBase and configure it
        ContextBase context = new ContextBase();

        // set a name for the context – this should be returned for the special key
        String expectedContextName = "myTestContext";
        context.setName(expectedContextName);

        // put a regular property
        String key = "myKey";
        String value = "myValue";
        context.putProperty(key, value);

        // Act & Assert: regular property retrieval
        assertEquals("The value returned for a known key should match the stored value",
                value, context.getProperty(key));

        // Act & Assert: special key CONTEXT_NAME should return the context name
        assertEquals("The special key CONTEXT_NAME should return the context's name",
                expectedContextName, context.getProperty(CoreConstants.CONTEXT_NAME_KEY));

        // Act & Assert: unknown key should return null
        assertNull("A non‑existent key should yield null",
                context.getProperty("nonExistentKey"));
    }
}
