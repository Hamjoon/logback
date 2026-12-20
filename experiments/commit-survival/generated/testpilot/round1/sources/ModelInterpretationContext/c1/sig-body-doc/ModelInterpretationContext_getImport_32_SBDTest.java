package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#getImport(String)}.
 */
public class ModelInterpretationContext_getImport_32_SBDTest {

    @Test
    public void testGetImport() {
        // Arrange: create a ModelInterpretationContext with a mocked Context
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Act & Assert: null input should yield null
        assertNull("getImport(null) should return null", mic.getImport(null));

        // Act & Assert: unknown stem should be returned unchanged
        String unknownStem = "some.unknown.Stem";
        assertEquals("Unknown stem should be returned unchanged",
                unknownStem, mic.getImport(unknownStem));

        // Arrange: add a known import mapping
        String stem = "myStem";
        String fqcn = "com.example.MyClass";
        mic.addImport(stem, fqcn);

        // Act & Assert: known stem should resolve to the fully‑qualified class name
        assertEquals("Known stem should resolve to its mapped class name",
                fqcn, mic.getImport(stem));
    }
}
