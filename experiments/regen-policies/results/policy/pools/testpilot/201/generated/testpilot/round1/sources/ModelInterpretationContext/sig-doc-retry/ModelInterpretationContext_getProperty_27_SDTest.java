package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#getProperty(String)}.
 * Verifies that a property defined in the local properties map is returned,
 * and that missing keys are delegated to the underlying {@link Context}.
 */
public class ModelInterpretationContext_getProperty_27_SDTest {

    @Test
    public void testGetProperty() {
        // Mock a Context that will be used for delegation
        Context mockContext = Mockito.mock(Context.class);
        // Stub the context to return a value for a specific key
        Mockito.when(mockContext.getProperty("ctxKey")).thenReturn("ctxValue");
        // For any other key the mock will return null (default behaviour)

        // Create the ModelInterpretationContext with the mocked Context
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Define a property directly in the ModelInterpretationContext.
        // The public API for adding a local property is `addProperty`.
        mic.addProperty("localKey", "localValue");

        // 1. Key present in the local map should return the local value
        assertEquals("localValue", mic.getProperty("localKey"));

        // 2. Key not present locally should be delegated to the Context
        assertEquals("ctxValue", mic.getProperty("ctxKey"));

        // 3. Key absent both locally and in the Context should return null
        assertNull(mic.getProperty("missingKey"));
    }
}
