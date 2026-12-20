package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#addImport(String, String)}.
 */
public class ModelInterpretationContext_addImport_29_SDTest {

    @Test
    public void testAddImport() {
        // Arrange: create a mock Context (ModelInterpretationContext needs a Context)
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Act: add an import and verify it is stored correctly
        mic.addImport("List", "java.util.List");
        String firstLookup = mic.getImport("List");
        assertEquals("java.util.List", firstLookup);

        // Act: add another import with the same stem – it should replace the previous entry
        mic.addImport("List", "java.util.ArrayList");
        String secondLookup = mic.getImport("List");
        assertEquals("java.util.ArrayList", secondLookup);

        // Verify that a non‑existent stem returns the stem itself (the current behavior of ModelInterpretationContext)
        assertEquals("Map", mic.getImport("Map"));
    }
}
