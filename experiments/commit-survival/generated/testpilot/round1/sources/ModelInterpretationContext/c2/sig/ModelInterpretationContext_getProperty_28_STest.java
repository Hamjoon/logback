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
        ModelInterpretationContext mic = new ModelInterpretationContext();
        mic.setContext(mockContext);

        // Act: set a known property and query it
        mic.setProperty("myKey", "myValue");
        String retrieved = mic.getProperty("myKey");

        // Assert: the value we get back matches what we set
        assertEquals("myValue", retrieved);

        // Also verify that an unknown key yields null (the contract of getProperty)
        assertNull(mic.getProperty("unknownKey"));
    }
}
