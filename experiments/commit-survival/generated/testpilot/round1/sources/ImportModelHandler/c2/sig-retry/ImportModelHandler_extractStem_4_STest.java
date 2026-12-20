package ch.qos.logback.core.model.processor;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link ImportModelHandler#extractStem(String)}.
 */
public class ImportModelHandler_extractStem_4_STest {

    @Test
    public void testExtractStem() {
        // 1. Fully‑qualified class name
        assertEquals("String", ImportModelHandler.extractStem("java.lang.String"));

        // 2. Simple class name (no package)
        assertEquals("String", ImportModelHandler.extractStem("String"));

        // 3. Inner class expressed with '$'
        assertEquals("Entry", ImportModelHandler.extractStem("java.util.Map$Entry"));

        // 4. Inner class expressed with '.' (some callers use this form)
        assertEquals("Entry", ImportModelHandler.extractStem("java.util.Map.Entry"));

        // 5. Null input should safely return null
        assertNull(ImportModelHandler.extractStem(null));

        // 6. Empty string should return empty string (no stem to extract)
        assertEquals("", ImportModelHandler.extractStem(""));

        // 7. Class name with array notation – the stem should be the component type name
        assertEquals("String", ImportModelHandler.extractStem("java.lang.String[]"));
    }
}
