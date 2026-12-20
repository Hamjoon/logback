package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#getImport(String)}.
 */
public class ModelInterpretationContext_getImport_31_SDTest {

    @Test
    public void testGetImport() {
        // Arrange: create a mock Context and a fresh ModelInterpretationContext
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Populate the import map with a couple of known stems
        mic.addImport("List", "java.util.List");
        mic.addImport("Map", "java.util.Map");

        // Act & Assert

        // 1. Known stem should be resolved to its fully‑qualified class name
        assertEquals("java.util.List", mic.getImport("List"));
        assertEquals("java.util.Map", mic.getImport("Map"));

        // 2. Unknown stem should be returned unchanged
        assertEquals("String", mic.getImport("String"));
        assertEquals("MyCustomClass", mic.getImport("MyCustomClass"));

        // 3. Null input should yield null output
        assertNull(mic.getImport(null));
    }
}
