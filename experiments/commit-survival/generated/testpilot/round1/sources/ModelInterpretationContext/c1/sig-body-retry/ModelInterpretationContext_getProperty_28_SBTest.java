package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#getProperty(String)}.
 */
public class ModelInterpretationContext_getProperty_28_SBTest {

    @Test
    public void testGetProperty() {
        // -----------------------------------------------------------------
        // Arrange – a mock Context that returns a known value for a given key
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getProperty("ctxKey")).thenReturn("ctxValue");

        // Create the ModelInterpretationContext under test
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Add a property that should be found in the local properties map
        // (ModelInterpretationContext exposes a `putProperty` method for this purpose)
        mic.putProperty("localKey", "localValue");

        // -----------------------------------------------------------------
        // Act & Assert – property found in the local map (first branch)
        // -----------------------------------------------------------------
        assertEquals("localValue", mic.getProperty("localKey"));
        // The underlying Context must not have been consulted for this key
        Mockito.verify(mockContext, Mockito.never()).getProperty("localKey");

        // -----------------------------------------------------------------
        // Act & Assert – property not in the local map, fallback to Context
        // -----------------------------------------------------------------
        assertEquals("ctxValue", mic.getProperty("ctxKey"));
        // The Context should have been queried exactly once for this key
        Mockito.verify(mockContext, Mockito.times(1)).getProperty("ctxKey");
    }
}
