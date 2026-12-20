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
        // Mock the only required collaborator for the constructor.
        Context mockContext = Mockito.mock(Context.class);

        // Create the instance under test using the available constructor.
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Register a known import.
        mic.addImport("knownStem", "com.example.KnownClass");

        // 1. Known stem should return the fully‑qualified class name.
        assertEquals("com.example.KnownClass", mic.getImport("knownStem"));

        // 2. Unknown stem should be returned unchanged.
        String unknownStem = "someOtherStem";
        assertEquals(unknownStem, mic.getImport(unknownStem));

        // 3. Null argument should return null.
        assertNull(mic.getImport(null));
    }
}
