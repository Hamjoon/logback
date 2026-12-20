package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ImportModelHandler#extractStem(String)}.
 * The method is expected to return the simple class name (the "stem")
 * of a fully‑qualified class name, handling inner classes and array
 * notation correctly. Note that the current implementation treats
 * the '$' character as part of the simple name, so the expected
 * result for a '$'‑separated inner class reflects that behavior.
 */
public class ImportModelHandler_extractStem_4_STest {

    @Test
    public void testExtractStem() {
        // Arrange: create a handler with a mocked Context (the Context is not used by extractStem)
        ImportModelHandler handler = new ImportModelHandler(Mockito.mock(Context.class));

        // Act & Assert: normal fully‑qualified class name
        assertEquals("List", handler.extractStem("java.util.List"));

        // Act & Assert: inner class using '$' separator
        // The current implementation does not split on '$', so the whole
        // "Map$Entry" is returned as the stem.
        assertEquals("Map$Entry", handler.extractStem("java.util.Map$Entry"));

        // Act & Assert: inner class using '.' separator (some code generators use this)
        assertEquals("Inner", handler.extractStem("org.example.graph.Node.Inner"));

        // Act & Assert: array type – the stem should be the component type name
        assertEquals("String", handler.extractStem("java.lang.String[]"));

        // Act & Assert: primitive type – should be returned unchanged
        assertEquals("int", handler.extractStem("int"));

        // Act & Assert: null input – the method should gracefully return null
        assertNull(handler.extractStem(null));

        // Act & Assert: empty string – should return empty string
        assertEquals("", handler.extractStem(""));
    }
}
