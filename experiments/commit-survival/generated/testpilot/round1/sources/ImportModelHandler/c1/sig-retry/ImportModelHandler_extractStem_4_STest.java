package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ImportModelHandler_extractStem_4_STest {

    @Test
    public void testExtractStem() {
        // ImportModelHandler requires a Context; ContextBase is a simple concrete implementation.
        ImportModelHandler handler = new ImportModelHandler(new ContextBase());

        // Fully‑qualified class name
        assertEquals("Appender", handler.extractStem("ch.qos.logback.core.Appender"));

        // Inner class (dollar sign notation)
        assertEquals("Entry", handler.extractStem("java.util.Map$Entry"));

        // Simple class name (no package)
        assertEquals("SimpleClass", handler.extractStem("SimpleClass"));

        // Empty string should return empty (no exception)
        assertEquals("", handler.extractStem(""));

        // Null input – the implementation returns null rather than throwing NPE
        assertNull(handler.extractStem(null));
    }
}
