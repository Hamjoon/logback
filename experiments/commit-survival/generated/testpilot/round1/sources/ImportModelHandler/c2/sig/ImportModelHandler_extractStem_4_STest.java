package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ImportModelHandler#extractStem(String)}.
 */
public class ImportModelHandler_extractStem_4_STest {

    @Test
    public void testExtractStem() {
        // Arrange: create a handler (the Context is not used by extractStem)
        Context mockContext = Mockito.mock(Context.class);
        ImportModelHandler handler = new ImportModelHandler(mockContext);

        // Act & Assert: various inputs and their expected stems
        // 1. Fully‑qualified class name
        assertEquals("String", handler.extractStem("java.lang.String"));

        // 2. Simple class name (no package)
        assertEquals("String", handler.extractStem("String"));

        // 3. Inner class expressed with '$'
        assertEquals("Entry", handler.extractStem("java.util.Map$Entry"));

        // 4. Inner class expressed with '.' (some callers use this form)
        assertEquals("Entry", handler.extractStem("java.util.Map.Entry"));

        // 5. Null input should safely return null
        assertNull(handler.extractStem(null));

        // 6. Empty string should return empty string (no stem to extract)
        assertEquals("", handler.extractStem(""));

        // 7. Class name with array notation – the stem should be the component type name
        assertEquals("String", handler.extractStem("java.lang.String[]"));
    }
}
