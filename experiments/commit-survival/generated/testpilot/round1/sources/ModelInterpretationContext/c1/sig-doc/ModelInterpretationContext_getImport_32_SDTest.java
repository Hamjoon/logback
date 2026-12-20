package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#getImport(String)}.
 */
public class ModelInterpretationContext_getImport_32_SDTest {

    @Test
    public void testGetImport() {
        // Arrange: create a ModelInterpretationContext with a mocked Context.
        // The Model is not required for the getImport logic, so we can pass null.
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext();
        mic.setContext(mockContext);

        // Add a known import mapping.
        mic.addImport("myStem", "com.example.MyClass");

        // Act & Assert: known stem returns the fully‑qualified class name.
        assertEquals("com.example.MyClass", mic.getImport("myStem"));

        // Act & Assert: unknown stem is returned unchanged.
        assertEquals("unknownStem", mic.getImport("unknownStem"));

        // Act & Assert: null input yields null output.
        assertNull(mic.getImport(null));
    }
}
