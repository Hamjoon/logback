package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#getProperty(String)}.
 */
public class ModelInterpretationContext_getProperty_27_STest {

    @Test
    public void testGetProperty() {
        // Mock a Context that returns a known value for a given key
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getProperty("ctxKey")).thenReturn("ctxValue");

        // Create the interpretation context with the mocked Context
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Set a property directly on the ModelInterpretationContext
        mic.setProperty("localKey", "localValue");

        // 1. Property defined locally should be returned
        assertEquals("localValue", mic.getProperty("localKey"));

        // 2. Property not defined locally but present in the underlying Context should be returned
        assertEquals("ctxValue", mic.getProperty("ctxKey"));

        // 3. Unknown property should return null
        assertNull(mic.getProperty("unknownKey"));
    }
}
