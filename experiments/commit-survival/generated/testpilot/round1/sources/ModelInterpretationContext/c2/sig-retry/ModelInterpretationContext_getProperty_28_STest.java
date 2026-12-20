package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#getProperty(String)}.
 */
public class ModelInterpretationContext_getProperty_28_STest {

    @Test
    public void testGetProperty() {
        // Arrange: create a mock Context and a fresh ModelInterpretationContext
        Context mockContext = Mockito.mock(Context.class);
        // ModelInterpretationContext does not have a no‑arg constructor; use the one that
        // accepts a Context instance.
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Act: set a known property and query it.
        // The API provides a putProperty method (not setProperty) for adding entries.
        mic.putProperty("myKey", "myValue");
        String retrieved = mic.getProperty("myKey");

        // Assert: the value we get back matches what we set.
        assertEquals("myValue", retrieved);

        // Also verify that an unknown key yields null (the contract of getProperty).
        assertNull(mic.getProperty("unknownKey"));
    }
}
